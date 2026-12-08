package com.writeandlearn.app.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.util.Locale

enum class AccentOption(val label: String, val locale: Locale, val piperDirName: String) {
    US("美式英语 (US)", Locale.US, "piper_en_us"),
    UK("英式英语 (UK)", Locale.UK, "piper_en_gb")
}

/**
 * 4 种内置离线 Piper-TTS 真人神经语音（2 女 2 男，区分年轻与成熟/年长）
 * 共用同一套 espeak-ng-data，按需解包对应 .onnx 与 .tokens.txt，切换快速流畅
 */
enum class VoiceProfile(
    val speakerName: String,
    val shortLabel: String,
    val detailLabel: String,
    val onnxFileName: String,
    val tokensFileName: String
) {
    FEMALE_YOUNG(
        speakerName = "Lessac",
        shortLabel = "年轻女声",
        detailLabel = "年轻女声 · Lessac（清亮标准）",
        onnxFileName = "en_US-lessac-medium.onnx",
        tokensFileName = "en_US-lessac-medium.tokens.txt"
    ),
    FEMALE_MATURE(
        speakerName = "Kristin",
        shortLabel = "年长女声",
        detailLabel = "年长女声 · Kristin（温润醇厚）",
        onnxFileName = "en_US-kristin-medium.onnx",
        tokensFileName = "en_US-kristin-medium.tokens.txt"
    ),
    MALE_YOUNG(
        speakerName = "Bryce",
        shortLabel = "年轻男声",
        detailLabel = "年轻男声 · Bryce（明朗阳光）",
        onnxFileName = "en_US-bryce-medium.onnx",
        tokensFileName = "en_US-bryce-medium.tokens.txt"
    ),
    MALE_MATURE(
        speakerName = "Joe",
        shortLabel = "年长男声",
        detailLabel = "年长男声 · Joe（低沉浑厚）",
        onnxFileName = "en_US-joe-medium.onnx",
        tokensFileName = "en_US-joe-medium.tokens.txt"
    )
}

enum class TtsBackendMode(val label: String) {
    PIPER_EMBEDDED("Piper-TTS 内置引擎"),
    PIPER_ENGINE_APP("Piper-TTS 系统插件引擎"),
    SYSTEM_FALLBACK("系统 TTS（兜底）"),
    UNAVAILABLE("等待配置 Piper-TTS")
}

/**
 * 100% 离线 Piper-TTS 神经语音引擎（已打包进 APK，内置 4 种男女老少真人音色）
 * 彻底取消自动发声，仅在用户手动点击朗读时发声。
 */
class OfflineTtsManager(
    context: Context,
    initialVoice: VoiceProfile = VoiceProfile.FEMALE_YOUNG,
    private val onStatusNotice: ((String) -> Unit)? = null
) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val synthMutex = Mutex()

    private var embeddedOfflineTts: OfflineTts? = null
    private var loadedVoice: VoiceProfile? = null
    private var activeModelDir: File? = null
    private var systemOrPluginTts: TextToSpeech? = null
    private var audioTrack: AudioTrack? = null
    private var currentTrackSampleRate: Int = 0
    private var ttsInitialized = false

    private val _backendMode = MutableStateFlow(TtsBackendMode.UNAVAILABLE)
    val backendMode: StateFlow<TtsBackendMode> = _backendMode.asStateFlow()

    private val _engineStatus = MutableStateFlow("正在初始化内置 Piper-TTS 神经语音...")
    val engineStatus: StateFlow<String> = _engineStatus.asStateFlow()

    private val _accent = MutableStateFlow(AccentOption.US)
    val accent: StateFlow<AccentOption> = _accent.asStateFlow()

    private val _voiceProfile = MutableStateFlow(initialVoice)
    val voiceProfile: StateFlow<VoiceProfile> = _voiceProfile.asStateFlow()

    private val _speechRate = MutableStateFlow(0.95f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _allowSystemFallback = MutableStateFlow(false)
    val allowSystemFallback: StateFlow<Boolean> = _allowSystemFallback.asStateFlow()

    init {
        refreshEngine()
    }

    fun refreshEngine() {
        scope.launch {
            synthMutex.withLock {
                if (initEmbeddedPiperLocked(_voiceProfile.value)) {
                    return@withLock
                }
                detectExternalPiperOrFallback()
            }
        }
    }

    fun setVoiceProfile(voice: VoiceProfile) {
        if (_voiceProfile.value == voice && loadedVoice == voice && embeddedOfflineTts != null) return
        _voiceProfile.value = voice
        scope.launch {
            synthMutex.withLock {
                stop()
                initEmbeddedPiperLocked(voice)
            }
        }
    }

    fun setAccent(option: AccentOption) {
        if (_accent.value == option) return
        _accent.value = option
        refreshEngine()
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate.coerceIn(0.55f, 1.35f)
        applyExternalTtsConfig()
    }

    fun setAllowSystemFallback(allow: Boolean) {
        _allowSystemFallback.value = allow
        if (_backendMode.value != TtsBackendMode.PIPER_EMBEDDED) {
            detectExternalPiperOrFallback()
        }
    }

    /**
     * 仅在用户主动点击朗读按钮时调用，绝不自动发声
     */
    fun speak(text: String) {
        val clean = sanitizeEnglishForPiper(text)
        if (clean.isEmpty()) {
            reportNotice("当前内容无可朗读的英文文本")
            return
        }

        scope.launch {
            synthMutex.withLock {
                val targetVoice = _voiceProfile.value
                if (_backendMode.value == TtsBackendMode.UNAVAILABLE ||
                    embeddedOfflineTts == null ||
                    loadedVoice != targetVoice
                ) {
                    initEmbeddedPiperLocked(targetVoice)
                }

                when (_backendMode.value) {
                    TtsBackendMode.PIPER_EMBEDDED -> {
                        val engine = embeddedOfflineTts
                        if (engine == null) {
                            reportNotice("内置 Piper-TTS 引擎未就绪，请稍候重试")
                            return@withLock
                        }
                        runCatching {
                            val generated = engine.generate(
                                text = clean,
                                sid = 0,
                                speed = _speechRate.value
                            )
                            if (generated.samples.isEmpty()) {
                                reportNotice("当前内容未生成语音，请确认包含有效英文单词")
                            } else {
                                playFloatSamplesStream(generated.samples, generated.sampleRate)
                            }
                        }.onFailure { err ->
                            val msg = "Piper 语音合成失败：${err.localizedMessage ?: err.javaClass.simpleName}"
                            _engineStatus.value = msg
                            reportNotice(msg)
                        }
                    }
                    TtsBackendMode.PIPER_ENGINE_APP,
                    TtsBackendMode.SYSTEM_FALLBACK -> {
                        if (!ttsInitialized) {
                            reportNotice("语音引擎正在初始化，请稍候再试")
                            return@withLock
                        }
                        applyExternalTtsConfig()
                        systemOrPluginTts?.speak(
                            clean,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "piper_tts_${System.currentTimeMillis()}"
                        )
                    }
                    TtsBackendMode.UNAVAILABLE -> {
                        reportNotice(_engineStatus.value)
                    }
                }
            }
        }
    }

    private fun sanitizeEnglishForPiper(raw: String): String {
        val noPhonetic = raw.replace(Regex("""/[^/]+/"""), " ")
        return noPhonetic
            .replace("\r", " ")
            .replace("\n", ". ")
            .replace(Regex("""[^\x20-\x7E]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    fun stop() {
        systemOrPluginTts?.stop()
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
        }
    }

    fun shutdown() {
        stop()
        systemOrPluginTts?.shutdown()
        systemOrPluginTts = null
        runCatching { audioTrack?.release() }
        audioTrack = null
        currentTrackSampleRate = 0
        runCatching { embeddedOfflineTts?.release() }
        embeddedOfflineTts = null
        loadedVoice = null
        scope.cancel()
    }

    private fun initEmbeddedPiperLocked(voice: VoiceProfile): Boolean {
        val modelDir = ensureVoiceAssetsExtracted(voice)
        if (modelDir == null) {
            _engineStatus.value = "未在 APK 中找到「${voice.shortLabel}」语音模型"
            return false
        }
        val onnxFile = File(modelDir, voice.onnxFileName).takeIf { it.exists() }
            ?: modelDir.listFiles()?.firstOrNull { it.name.endsWith(".onnx") }
        val tokensFile = File(modelDir, voice.tokensFileName).takeIf { it.exists() }
            ?: File(modelDir, "tokens.txt")
        val espeakDir = File(modelDir, "espeak-ng-data")

        if (onnxFile == null || !tokensFile.exists() || !isEspeakComplete(espeakDir)) {
            _engineStatus.value = "Piper 语音模型文件不完整（${voice.shortLabel}）"
            return false
        }

        return runCatching {
            _engineStatus.value = "正在切换人声：${voice.detailLabel}..."
            val vitsConfig = OfflineTtsVitsModelConfig(
                model = onnxFile.absolutePath,
                lexicon = "",
                tokens = tokensFile.absolutePath,
                dataDir = espeakDir.absolutePath,
                dictDir = "",
                noiseScale = 0.667f,
                noiseScaleW = 0.8f,
                lengthScale = 1.0f
            )
            val modelConfig = OfflineTtsModelConfig(
                vits = vitsConfig,
                numThreads = 2,
                debug = false,
                provider = "cpu"
            )
            val ttsConfig = OfflineTtsConfig(
                model = modelConfig,
                ruleFsts = "",
                ruleFars = "",
                maxNumSentences = 1,
                silenceScale = 0.2f
            )

            runCatching { embeddedOfflineTts?.release() }
            val instance = OfflineTts(assetManager = null, config = ttsConfig)
            embeddedOfflineTts = instance
            loadedVoice = voice
            activeModelDir = modelDir
            _backendMode.value = TtsBackendMode.PIPER_EMBEDDED
            _engineStatus.value = "已就绪 · ${voice.detailLabel} (${instance.sampleRate()}Hz)"
            true
        }.getOrElse { err ->
            _engineStatus.value = "内置 Piper-TTS 初始化失败：${err.localizedMessage ?: err.javaClass.simpleName}"
            false
        }
    }

    /**
     * 按需解包：公共 espeak-ng-data 仅解包一次，各人声 .onnx / .tokens.txt 仅在首次选用时解包
     */
    private fun ensureVoiceAssetsExtracted(voice: VoiceProfile): File? {
        val assetRoot = "piper_en_us"
        val entries = runCatching { appContext.assets.list(assetRoot) }.getOrNull()
        if (entries.isNullOrEmpty()) return null

        val destDir = File(appContext.filesDir, assetRoot).apply { mkdirs() }
        val espeakDir = File(destDir, "espeak-ng-data")
        val espeakMarker = File(destDir, ".espeak_v4_ok")
        if (!espeakMarker.exists() || !isEspeakComplete(espeakDir)) {
            _engineStatus.value = "正在初始化 Piper 离线音素词典..."
            copyAssetRecursively("$assetRoot/espeak-ng-data", espeakDir)
            if (isEspeakComplete(espeakDir)) {
                espeakMarker.writeText("ok")
            }
        }

        // 解包选定人声的 .onnx 与 .tokens.txt
        val onnxDest = File(destDir, voice.onnxFileName)
        if (!onnxDest.exists() || onnxDest.length() < 1024 * 1024) {
            _engineStatus.value = "正在载入人声：${voice.shortLabel}..."
            copySingleAsset("$assetRoot/${voice.onnxFileName}", onnxDest)
        }
        val tokensDest = File(destDir, voice.tokensFileName)
        if (!tokensDest.exists() || tokensDest.length() == 0L) {
            if (!copySingleAsset("$assetRoot/${voice.tokensFileName}", tokensDest)) {
                copySingleAsset("$assetRoot/tokens.txt", File(destDir, "tokens.txt"))
            }
        }

        return destDir
    }

    private fun copySingleAsset(assetPath: String, destFile: File): Boolean {
        return runCatching {
            destFile.parentFile?.mkdirs()
            appContext.assets.open(assetPath).use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            true
        }.getOrDefault(false)
    }

    private fun isEspeakComplete(espeakDir: File): Boolean {
        return espeakDir.exists() &&
            File(espeakDir, "phontab").exists() &&
            File(espeakDir, "phondata").exists() &&
            File(espeakDir, "phonindex").exists() &&
            File(espeakDir, "en_dict").exists() &&
            File(espeakDir, "lang/gmw/en-US").exists()
    }

    private fun playFloatSamplesStream(samples: FloatArray, sampleRate: Int) {
        val safeRate = if (sampleRate > 0) sampleRate else 22050
        val minBuf = AudioTrack.getMinBufferSize(
            safeRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT
        ).coerceAtLeast(safeRate * 4 / 2)

        if (audioTrack == null || currentTrackSampleRate != safeRate) {
            runCatching {
                audioTrack?.stop()
                audioTrack?.release()
            }
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                        .setSampleRate(safeRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            currentTrackSampleRate = safeRate
        }

        val track = audioTrack ?: return
        runCatching {
            track.pause()
            track.flush()
            track.play()
            var offset = 0
            val chunkSize = 4096
            while (offset < samples.size) {
                val count = minOf(chunkSize, samples.size - offset)
                val written = track.write(samples, offset, count, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) break
                offset += written
            }
        }
    }

    private fun detectExternalPiperOrFallback() {
        val probe = TextToSpeech(appContext) { status ->
            if (status != TextToSpeech.SUCCESS) {
                _backendMode.value = TtsBackendMode.UNAVAILABLE
                return@TextToSpeech
            }
            val engines = systemOrPluginTts?.engines.orEmpty()
            val piperEngine = engines.firstOrNull { info ->
                val combined = "${info.name} ${info.label}".lowercase()
                combined.contains("piper") || combined.contains("sherpa")
            }

            if (piperEngine != null) {
                systemOrPluginTts?.shutdown()
                systemOrPluginTts = TextToSpeech(appContext, { s ->
                    if (s == TextToSpeech.SUCCESS) {
                        ttsInitialized = true
                        applyExternalTtsConfig()
                        _backendMode.value = TtsBackendMode.PIPER_ENGINE_APP
                        _engineStatus.value = "Piper-TTS 插件已连接：${piperEngine.label}"
                    }
                }, piperEngine.name)
            } else if (_allowSystemFallback.value) {
                ttsInitialized = true
                applyExternalTtsConfig()
                _backendMode.value = TtsBackendMode.SYSTEM_FALLBACK
                _engineStatus.value = "当前使用系统 TTS 兜底（手动点按朗读）"
            } else {
                ttsInitialized = false
                _backendMode.value = TtsBackendMode.UNAVAILABLE
            }
        }
        systemOrPluginTts?.shutdown()
        systemOrPluginTts = probe
    }

    private fun applyExternalTtsConfig() {
        systemOrPluginTts?.let { tts ->
            tts.language = _accent.value.locale
            tts.setSpeechRate(_speechRate.value)
        }
    }

    private fun copyAssetRecursively(assetPath: String, destFile: File) {
        val children = runCatching { appContext.assets.list(assetPath) }.getOrNull()
        if (!children.isNullOrEmpty()) {
            destFile.mkdirs()
            for (child in children) {
                copyAssetRecursively("$assetPath/$child", File(destFile, child))
            }
        } else {
            copySingleAsset(assetPath, destFile)
        }
    }

    private fun reportNotice(msg: String) {
        onStatusNotice?.invoke(msg)
    }
}
