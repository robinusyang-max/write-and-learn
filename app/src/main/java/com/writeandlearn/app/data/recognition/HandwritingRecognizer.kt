package com.writeandlearn.app.data.recognition

import android.content.Context
import com.google.mlkit.common.model.DownloadConditions
import com.writeandlearn.app.R
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * 单个手写轨迹点（兼容 S Pen 压感与 ML Kit 时间戳）
 */
data class StylusPoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 0.5f,
    val timestampMs: Long = System.currentTimeMillis()
)

data class StylusStroke(
    val points: List<StylusPoint>,
    val colorArgb: Long,
    val baseWidthPx: Float
)

enum class DiffStatus {
    MATCH,      // 正确一致
    WRONG,      // 替换错误（识别出不同字母/词）
    MISSING,    // 漏写
    EXTRA       // 多写
}

/**
 * 字符级精细差异片段（用于红绿高亮指出具体错在哪里）
 */
data class CharDiffToken(
    val char: Char,
    val status: DiffStatus
)

/**
 * 结构化单词级差异描述（UI 层按当前语言动态渲染）
 */
sealed class WordDiffKind {
    data object Match : WordDiffKind()
    data class Missing(val expected: String) : WordDiffKind()
    data class Extra(val recognized: String) : WordDiffKind()
    data class Replace(val recognized: String, val expected: String, val confusable: Boolean) : WordDiffKind()

    fun resolve(context: Context): String = when (this) {
        Match -> context.getString(R.string.word_diff_match)
        is Missing -> context.getString(R.string.word_diff_missing, expected)
        is Extra -> context.getString(R.string.word_diff_extra, recognized)
        is Replace -> if (confusable) {
            context.getString(R.string.word_diff_replace_confusable, recognized, expected)
        } else {
            context.getString(R.string.word_diff_replace, recognized, expected)
        }
    }
}

/**
 * 单词级错误明细（帮助区分「手写识别偏差」还是「拼写错误」）
 */
data class WordDiffSummary(
    val recognizedWord: String,
    val expectedWord: String,
    val isMatch: Boolean,
    val likelyHandwritingConfusion: Boolean,
    val detailKind: WordDiffKind
)

/**
 * 结构化诊断提示（UI 层按当前语言动态渲染）
 */
sealed class DiagnosisMessage {
    data object EmptyStrokes : DiagnosisMessage()
    data object ExactMatch : DiagnosisMessage()
    data object BlankRecognized : DiagnosisMessage()
    data object ConfusionOnly : DiagnosisMessage()
    data class VeryClose(val percent: Int) : DiagnosisMessage()
    data object DiffDetected : DiagnosisMessage()
    data object ManualOverrideCorrect : DiagnosisMessage()

    fun resolve(context: Context): String = when (this) {
        EmptyStrokes -> context.getString(R.string.diag_hint_empty_strokes)
        ExactMatch -> context.getString(R.string.diag_hint_exact)
        BlankRecognized -> context.getString(R.string.diag_hint_blank_rec)
        ConfusionOnly -> context.getString(R.string.diag_hint_confusion)
        is VeryClose -> context.getString(R.string.diag_hint_close, percent)
        DiffDetected -> context.getString(R.string.diag_hint_diff)
        ManualOverrideCorrect -> context.getString(R.string.diag_hint_manual_override)
    }
}

/**
 * 结构化离线模型状态（UI 层按当前语言动态渲染）
 */
sealed class RecognizerModelStatus {
    data object Checking : RecognizerModelStatus()
    data object IdentifierNotFound : RecognizerModelStatus()
    data object Ready : RecognizerModelStatus()
    data object NeedDownload : RecognizerModelStatus()
    data object CheckFailed : RecognizerModelStatus()
    data object Downloading : RecognizerModelStatus()
    data class DownloadFailed(val detail: String?) : RecognizerModelStatus()

    fun resolve(context: Context): String = when (this) {
        Checking -> context.getString(R.string.mlkit_checking)
        IdentifierNotFound -> context.getString(R.string.mlkit_no_id)
        Ready -> context.getString(R.string.mlkit_ready)
        NeedDownload -> context.getString(R.string.mlkit_need_download)
        CheckFailed -> context.getString(R.string.mlkit_check_failed)
        Downloading -> context.getString(R.string.mlkit_downloading)
        is DownloadFailed -> context.getString(
            R.string.mlkit_download_failed,
            detail ?: context.getString(R.string.mlkit_no_network)
        )
    }
}

/**
 * 拼写逐字比对结果
 */
data class SpellingCheckResult(
    val recognizedText: String,
    val candidates: List<String>,
    val targetText: String,
    val isMatch: Boolean,
    val similarity: Float,
    val recognizedDiff: List<CharDiffToken> = emptyList(),
    val expectedDiff: List<CharDiffToken> = emptyList(),
    val wordDiffs: List<WordDiffSummary> = emptyList(),
    val diagnosisMessage: DiagnosisMessage = DiagnosisMessage.DiffDetected,
    val isLikelyRecognitionError: Boolean = false,
    val isUserOverriddenCorrect: Boolean = false
)

/**
 * Google ML Kit 端侧离线英文手写识别封装（支持逐字标错与识别误差诊断）
 */
class HandwritingRecognizer {

    private val _modelState = MutableStateFlow<RecognizerModelStatus>(RecognizerModelStatus.Checking)
    val modelState: StateFlow<RecognizerModelStatus> = _modelState.asStateFlow()

    private val _isModelReady = MutableStateFlow(false)
    val isModelReady: StateFlow<Boolean> = _isModelReady.asStateFlow()

    private var recognizer: DigitalInkRecognizer? = null
    private var model: DigitalInkRecognitionModel? = null

    init {
        prepareModel()
    }

    fun prepareModel() {
        val identifier = runCatching {
            DigitalInkRecognitionModelIdentifier.fromLanguageTag("en-US")
        }.getOrNull()
        if (identifier == null) {
            _modelState.value = RecognizerModelStatus.IdentifierNotFound
            return
        }
        val builtModel = DigitalInkRecognitionModel.builder(identifier).build()
        model = builtModel
        recognizer = DigitalInkRecognition.getClient(
            DigitalInkRecognizerOptions.builder(builtModel).build()
        )

        val remoteModelManager = RemoteModelManager.getInstance()
        remoteModelManager.isModelDownloaded(builtModel)
            .addOnSuccessListener { downloaded ->
                if (downloaded) {
                    _isModelReady.value = true
                    _modelState.value = RecognizerModelStatus.Ready
                } else {
                    _modelState.value = RecognizerModelStatus.NeedDownload
                    downloadModel()
                }
            }
            .addOnFailureListener {
                _modelState.value = RecognizerModelStatus.CheckFailed
            }
    }

    fun downloadModel() {
        val targetModel = model ?: return
        _modelState.value = RecognizerModelStatus.Downloading
        RemoteModelManager.getInstance()
            .download(targetModel, DownloadConditions.Builder().build())
            .addOnSuccessListener {
                _isModelReady.value = true
                _modelState.value = RecognizerModelStatus.Ready
            }
            .addOnFailureListener { e ->
                _isModelReady.value = false
                _modelState.value = RecognizerModelStatus.DownloadFailed(e.localizedMessage)
            }
    }

    /**
     * 识别 S Pen 手写笔迹并与目标英文单词/句子逐字比对，指出具体错误处与可能原因
     */
    suspend fun recognizeAndCheck(
        strokes: List<StylusStroke>,
        targetText: String
    ): SpellingCheckResult {
        val activeRecognizer = recognizer
        if (activeRecognizer == null || !_isModelReady.value || strokes.isEmpty()) {
            return SpellingCheckResult(
                recognizedText = "",
                candidates = emptyList(),
                targetText = targetText,
                isMatch = false,
                similarity = 0f,
                diagnosisMessage = DiagnosisMessage.EmptyStrokes
            )
        }

        val inkBuilder = Ink.builder()
        for (stroke in strokes) {
            if (stroke.points.isEmpty()) continue
            val sb = Ink.Stroke.builder()
            for (pt in stroke.points) {
                sb.addPoint(Ink.Point.create(pt.x, pt.y, pt.timestampMs))
            }
            inkBuilder.addStroke(sb.build())
        }

        val candidates = suspendCancellableCoroutine<List<String>> { cont ->
            activeRecognizer.recognize(inkBuilder.build())
                .addOnSuccessListener { result ->
                    cont.resume(result.candidates.take(5).map { it.text.trim() }.filter { it.isNotEmpty() })
                }
                .addOnFailureListener {
                    cont.resume(emptyList())
                }
        }

        val normalizedTarget = normalizeForCompare(targetText)
        val matchedCandidate = candidates.firstOrNull { normalizeForCompare(it) == normalizedTarget }
        val topText = matchedCandidate ?: candidates.firstOrNull().orEmpty()
        val normalizedRecognized = normalizeForCompare(topText)
        val similarity = computeSimilarity(normalizedRecognized, normalizedTarget)
        val isMatch = matchedCandidate != null || similarity >= 0.98f

        val (recDiff, expDiff) = buildCharDiff(normalizedRecognized, normalizedTarget)
        val wordDiffs = buildWordDiffs(normalizedRecognized, normalizedTarget)
        val hasConfusionOnly = !isMatch && wordDiffs.any { !it.isMatch } &&
            wordDiffs.filter { !it.isMatch }.all { it.likelyHandwritingConfusion }
        val likelyRecError = !isMatch && (hasConfusionOnly || similarity >= 0.82f)

        val diagnosisMessage = when {
            isMatch -> DiagnosisMessage.ExactMatch
            topText.isBlank() -> DiagnosisMessage.BlankRecognized
            hasConfusionOnly -> DiagnosisMessage.ConfusionOnly
            similarity >= 0.82f -> DiagnosisMessage.VeryClose((similarity * 100).toInt())
            else -> DiagnosisMessage.DiffDetected
        }

        return SpellingCheckResult(
            recognizedText = topText,
            candidates = candidates,
            targetText = targetText,
            isMatch = isMatch,
            similarity = similarity,
            recognizedDiff = recDiff,
            expectedDiff = expDiff,
            wordDiffs = wordDiffs,
            diagnosisMessage = diagnosisMessage,
            isLikelyRecognitionError = likelyRecError
        )
    }

    /**
     * 基于编辑距离回溯生成逐字符 Diff，精准标出每一处多写/漏写/写错的字母
     */
    private fun buildCharDiff(recognized: String, expected: String): Pair<List<CharDiffToken>, List<CharDiffToken>> {
        val n = recognized.length
        val m = expected.length
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in 0..n) dp[i][0] = i
        for (j in 0..m) dp[0][j] = j
        for (i in 1..n) {
            for (j in 1..m) {
                val cost = if (recognized[i - 1] == expected[j - 1]) 0 else 1
                dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
            }
        }

        val recTokens = mutableListOf<CharDiffToken>()
        val expTokens = mutableListOf<CharDiffToken>()
        var i = n
        var j = m
        while (i > 0 || j > 0) {
            when {
                i > 0 && j > 0 && recognized[i - 1] == expected[j - 1] -> {
                    recTokens.add(CharDiffToken(recognized[i - 1], DiffStatus.MATCH))
                    expTokens.add(CharDiffToken(expected[j - 1], DiffStatus.MATCH))
                    i--
                    j--
                }
                i > 0 && j > 0 && dp[i][j] == dp[i - 1][j - 1] + 1 -> {
                    recTokens.add(CharDiffToken(recognized[i - 1], DiffStatus.WRONG))
                    expTokens.add(CharDiffToken(expected[j - 1], DiffStatus.WRONG))
                    i--
                    j--
                }
                i > 0 && dp[i][j] == dp[i - 1][j] + 1 -> {
                    recTokens.add(CharDiffToken(recognized[i - 1], DiffStatus.EXTRA))
                    i--
                }
                else -> {
                    expTokens.add(CharDiffToken(expected[j - 1], DiffStatus.MISSING))
                    j--
                }
            }
        }
        return Pair(recTokens.reversed(), expTokens.reversed())
    }

    /**
     * 逐词对齐并分析常见手写识别易混字母对（用于辅助区分笔迹识别误差 vs 拼写错误）
     */
    private fun buildWordDiffs(recognized: String, expected: String): List<WordDiffSummary> {
        val recWords = recognized.split(" ").filter { it.isNotEmpty() }
        val expWords = expected.split(" ").filter { it.isNotEmpty() }
        val maxLen = maxOf(recWords.size, expWords.size)
        val list = mutableListOf<WordDiffSummary>()
        for (idx in 0 until maxLen) {
            val r = recWords.getOrNull(idx).orEmpty()
            val e = expWords.getOrNull(idx).orEmpty()
            if (r == e) {
                list.add(WordDiffSummary(r, e, isMatch = true, likelyHandwritingConfusion = false, detailKind = WordDiffKind.Match))
            } else if (r.isEmpty()) {
                list.add(WordDiffSummary("", e, isMatch = false, likelyHandwritingConfusion = false, detailKind = WordDiffKind.Missing(e)))
            } else if (e.isEmpty()) {
                list.add(WordDiffSummary(r, "", isMatch = false, likelyHandwritingConfusion = false, detailKind = WordDiffKind.Extra(r)))
            } else {
                val confusable = isLikelyVisualConfusion(r, e)
                list.add(
                    WordDiffSummary(
                        recognizedWord = r,
                        expectedWord = e,
                        isMatch = false,
                        likelyHandwritingConfusion = confusable,
                        detailKind = WordDiffKind.Replace(r, e, confusable)
                    )
                )
            }
        }
        return list
    }

    private fun isLikelyVisualConfusion(rec: String, exp: String): Boolean {
        if (kotlin.math.abs(rec.length - exp.length) > 1) return false
        if (rec.length == exp.length) {
            val diffs = rec.indices.filter { rec[it] != exp[it] }
            if (diffs.isEmpty() || diffs.size > 2) return false
            return diffs.all { idx -> isConfusablePair(rec[idx], exp[idx]) }
        }
        // 长度差 1：常见连笔如 rn/m、cl/d、vv/w
        val pairs = listOf("rn" to "m", "cl" to "d", "vv" to "w", "ri" to "n", "ii" to "u")
        return pairs.any { (a, b) -> rec.replace(a, b) == exp || exp.replace(a, b) == rec }
    }

    private fun isConfusablePair(a: Char, b: Char): Boolean {
        val pair = setOf(a, b)
        return pair in CONFUSABLE_CHAR_PAIRS
    }

    private fun normalizeForCompare(raw: String): String =
        raw.lowercase().replace(Regex("""[^a-z0-9\s']"""), "").replace(Regex("""\s+"""), " ").trim()

    private fun computeSimilarity(a: String, b: String): Float {
        if (a.isEmpty() && b.isEmpty()) return 1f
        if (a.isEmpty() || b.isEmpty()) return 0f
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
            }
        }
        val maxLen = maxOf(a.length, b.length)
        return (1f - dp[a.length][b.length].toFloat() / maxLen.toFloat()).coerceIn(0f, 1f)
    }

    fun close() {
        recognizer?.close()
        recognizer = null
    }

    companion object {
        private val CONFUSABLE_CHAR_PAIRS = setOf(
            setOf('a', 'o'), setOf('a', 'e'), setOf('a', 'u'), setOf('a', 'd'),
            setOf('c', 'e'), setOf('c', 'o'),
            setOf('g', 'q'), setOf('g', 'y'), setOf('g', '9'),
            setOf('h', 'b'), setOf('h', 'n'), setOf('h', 'k'),
            setOf('i', 'l'), setOf('i', 'j'), setOf('i', 't'), setOf('l', 't'),
            setOf('m', 'n'), setOf('n', 'r'), setOf('n', 'u'), setOf('u', 'v'),
            setOf('r', 'v'), setOf('s', '5'), setOf('z', '2'), setOf('o', '0'),
            setOf('f', 't'), setOf('p', 'b'), setOf('d', 'b')
        )
    }
}
