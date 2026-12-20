package com.writeandlearn.app.ui

import android.app.Application
import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.writeandlearn.app.R
import com.writeandlearn.app.data.audio.AccentOption
import com.writeandlearn.app.data.audio.OfflineTtsManager
import com.writeandlearn.app.data.audio.TtsUiMessage
import com.writeandlearn.app.data.audio.VoiceProfile
import com.writeandlearn.app.data.db.DeckWithCount
import com.writeandlearn.app.data.db.StudyCardEntity
import com.writeandlearn.app.data.prefs.UserPreferences
import com.writeandlearn.app.data.recognition.DiagnosisMessage
import com.writeandlearn.app.data.recognition.HandwritingRecognizer
import com.writeandlearn.app.data.recognition.SpellingCheckResult
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.data.repository.StudyRepository
import com.writeandlearn.app.domain.fsrs.ReviewRating
import com.writeandlearn.app.domain.parser.ImportParserStrings
import com.writeandlearn.app.i18n.AppLanguage
import com.writeandlearn.app.ui.components.PaperBackgroundStyle
import com.writeandlearn.app.ui.components.ToolbarThemeStyle
import com.writeandlearn.app.ui.theme.PracticeFontPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(@StringRes val titleResId: Int) {
    DASHBOARD(R.string.nav_dashboard),
    TRACING(R.string.nav_tracing),
    DICTATION(R.string.nav_dictation),
    COPYBOOK(R.string.nav_copybook),
    SETTINGS(R.string.nav_settings)
}

/**
 * 全局状态横幅消息（结构化模型，切换语言时实时更新文本）
 */
sealed class BannerMessage {
    data class TtsNotice(val message: TtsUiMessage) : BannerMessage()
    data class ImportSuccess(val displayName: String, val count: Int) : BannerMessage()
    data object ImportEmpty : BannerMessage()
    data class ImportFailed(val detail: String?) : BannerMessage()

    fun resolve(context: Context): String = when (this) {
        is TtsNotice -> message.resolve(context)
        is ImportSuccess -> context.getString(R.string.banner_import_success, displayName, count)
        ImportEmpty -> context.getString(R.string.banner_import_empty)
        is ImportFailed -> context.getString(
            R.string.banner_import_failed,
            detail ?: context.getString(R.string.common_unknown_error)
        )
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudyRepository(application)
    private val prefs = UserPreferences(application)
    val recognizer = HandwritingRecognizer()

    private val _statusBanner = MutableStateFlow<BannerMessage?>(null)
    val statusBanner: StateFlow<BannerMessage?> = _statusBanner.asStateFlow()

    // 应用语言偏好（默认 SYSTEM，与 Android 13+ LocaleManager 双向同步）
    private val _appLanguage = MutableStateFlow(prefs.loadAppLanguage())
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _systemLocaleRevision = MutableStateFlow(0)
    val systemLocaleRevision: StateFlow<Int> = _systemLocaleRevision.asStateFlow()

    val ttsManager = OfflineTtsManager(
        context = application,
        initialVoice = prefs.loadVoiceProfile()
    ) { notice ->
        _statusBanner.value = BannerMessage.TtsNotice(notice)
    }

    // 启动自动恢复上次关闭时的页面与文库
    private val _selectedTab = MutableStateFlow(prefs.loadLastTab())
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedDeckId = MutableStateFlow<Long?>(prefs.loadLastDeckId())
    val selectedDeckId: StateFlow<Long?> = _selectedDeckId.asStateFlow()

    // 全局练字偏好（自动持久化，默认为上一次使用后的选择）
    private val _fontPreset = MutableStateFlow(prefs.loadFontPreset())
    val fontPreset: StateFlow<PracticeFontPreset> = _fontPreset.asStateFlow()

    private val _paperStyle = MutableStateFlow(prefs.loadPaperStyle())
    val paperStyle: StateFlow<PaperBackgroundStyle> = _paperStyle.asStateFlow()

    private val _toolbarThemeStyle = MutableStateFlow(prefs.loadToolbarThemeStyle())
    val toolbarThemeStyle: StateFlow<ToolbarThemeStyle> = _toolbarThemeStyle.asStateFlow()

    private val _stylusOnly = MutableStateFlow(prefs.loadStylusOnly())
    val stylusOnly: StateFlow<Boolean> = _stylusOnly.asStateFlow()

    private val _traceAlpha = MutableStateFlow(prefs.loadTraceAlpha())
    val traceAlpha: StateFlow<Float> = _traceAlpha.asStateFlow()

    private val _fontSizeSp = MutableStateFlow(prefs.loadFontSizeSp())
    val fontSizeSp: StateFlow<Float> = _fontSizeSp.asStateFlow()

    private val _strokeWidthPx = MutableStateFlow(prefs.loadStrokeWidthPx())
    val strokeWidthPx: StateFlow<Float> = _strokeWidthPx.asStateFlow()

    // 实时教材列表与 FSRS 统计
    val decks: StateFlow<List<DeckWithCount>> = repository.observeDecks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val newCount: StateFlow<Int> = repository.observeNewCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val dueReviewCount: StateFlow<Int> = repository.observeDueReviewCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val reinforceCount: StateFlow<Int> = repository.observeReinforceCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val todayReviewCount: StateFlow<Int> = repository.observeTodayReviewCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    @Suppress("OPT_IN_USAGE")
    val activeDeckCards: StateFlow<List<StudyCardEntity>> = _selectedDeckId
        .flatMapLatest { id ->
            if (id == null) repository.observeAllCards() else repository.observeCardsByDeck(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // 听写背词队列
    private val _studyQueue = MutableStateFlow<List<StudyCardEntity>>(emptyList())
    val studyQueue: StateFlow<List<StudyCardEntity>> = _studyQueue.asStateFlow()

    private val _reinforceMode = MutableStateFlow(false)
    val reinforceMode: StateFlow<Boolean> = _reinforceMode.asStateFlow()

    private val _lastCheckResult = MutableStateFlow<SpellingCheckResult?>(null)
    val lastCheckResult: StateFlow<SpellingCheckResult?> = _lastCheckResult.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeOfflineData()
            refreshStudyQueue()
        }
    }

    /**
     * 启动时与 Android 13+ 系统「应用专属语言」双向同步（若系统端修改过，以系统为准；若系统为空但本地存有自选语种，则回写系统）
     */
    fun syncPlatformAppLanguage(context: Context) {
        val saved = prefs.loadAppLanguage()
        val platform = AppLanguage.readPlatformAppLanguage(context)
        if (platform != null && platform != AppLanguage.SYSTEM && platform != saved) {
            _appLanguage.value = platform
            prefs.saveAppLanguage(platform)
        } else if (platform == AppLanguage.SYSTEM && saved != AppLanguage.SYSTEM) {
            AppLanguage.applyPlatformAppLanguage(context, saved)
        } else {
            _appLanguage.value = saved
        }
        _systemLocaleRevision.value += 1
    }

    /**
     * App 内瞬间热切换语言：立即更新 StateFlow（零重启、零丢笔迹与进度），并双向持久化至 prefs 与 LocaleManager
     */
    fun setAppLanguage(language: AppLanguage, activityContext: Context) {
        _appLanguage.value = language
        prefs.saveAppLanguage(language)
        AppLanguage.applyPlatformAppLanguage(activityContext, language)
        _systemLocaleRevision.value += 1
    }

    fun onSystemConfigurationChanged(context: Context) {
        val platform = AppLanguage.readPlatformAppLanguage(context)
        if (platform != null && platform != _appLanguage.value && platform != AppLanguage.SYSTEM) {
            _appLanguage.value = platform
            prefs.saveAppLanguage(platform)
        }
        _systemLocaleRevision.value += 1
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
        prefs.saveLastTab(tab)
        if (tab == AppTab.DICTATION) {
            refreshStudyQueue()
        }
    }

    fun selectDeck(deckId: Long?, jumpToTab: AppTab? = null) {
        _selectedDeckId.value = deckId
        prefs.saveLastDeckId(deckId)
        _reinforceMode.value = false
        refreshStudyQueue()
        if (jumpToTab != null) {
            _selectedTab.value = jumpToTab
            prefs.saveLastTab(jumpToTab)
        }
    }

    fun startReinforcementMode() {
        _reinforceMode.value = true
        _selectedTab.value = AppTab.DICTATION
        prefs.saveLastTab(AppTab.DICTATION)
        refreshStudyQueue()
    }

    fun refreshStudyQueue() {
        viewModelScope.launch {
            _lastCheckResult.value = null
            _studyQueue.value = repository.getStudyQueue(
                deckId = if (_reinforceMode.value) null else _selectedDeckId.value,
                reinforceOnly = _reinforceMode.value
            )
        }
    }

    /**
     * 恢复描红 / 听写 / 文章上次关闭时的卡片索引（优先精确匹配 cardId，其次回退到保存的序号）
     */
    fun resolveSavedCardIndex(mode: String, cards: List<StudyCardEntity>): Int {
        if (cards.isEmpty()) return 0
        val deckId = _selectedDeckId.value
        val savedCardId = prefs.loadSavedCardId(mode, deckId)
        if (savedCardId > 0L) {
            val matchedIndex = cards.indexOfFirst { it.id == savedCardId }
            if (matchedIndex >= 0) return matchedIndex
        }
        return prefs.loadSavedIndex(mode, deckId).coerceIn(0, cards.lastIndex)
    }

    /**
     * 实时保存当前学习到的段落/卡片位置
     */
    fun saveCardProgress(mode: String, card: StudyCardEntity?, index: Int) {
        if (card == null) return
        prefs.saveCardProgress(mode, _selectedDeckId.value, card.id, index)
    }

    fun setFontPreset(preset: PracticeFontPreset) {
        _fontPreset.value = preset
        prefs.saveFontPreset(preset)
    }

    fun setPaperStyle(style: PaperBackgroundStyle) {
        _paperStyle.value = style
        prefs.savePaperStyle(style)
    }

    fun setToolbarThemeStyle(style: ToolbarThemeStyle) {
        _toolbarThemeStyle.value = style
        prefs.saveToolbarThemeStyle(style)
    }

    fun setVoiceProfile(voice: VoiceProfile) {
        prefs.saveVoiceProfile(voice)
        ttsManager.setVoiceProfile(voice)
    }

    fun setStylusOnly(enabled: Boolean) {
        _stylusOnly.value = enabled
        prefs.saveStylusOnly(enabled)
    }

    fun setTraceAlpha(alpha: Float) {
        _traceAlpha.value = alpha
        prefs.saveTraceAlpha(alpha)
    }

    fun setFontSizeSp(sizeSp: Float) {
        _fontSizeSp.value = sizeSp
        prefs.saveFontSizeSp(sizeSp)
    }

    fun setStrokeWidthPx(widthPx: Float) {
        _strokeWidthPx.value = widthPx
        prefs.saveStrokeWidthPx(widthPx)
    }

    fun setAccent(option: AccentOption) {
        ttsManager.setAccent(option)
    }

    fun setSpeechRate(rate: Float) {
        ttsManager.setSpeechRate(rate)
    }

    fun setAllowSystemTtsFallback(allow: Boolean) {
        ttsManager.setAllowSystemFallback(allow)
    }

    fun refreshPiperEngine() {
        ttsManager.refreshEngine()
    }

    fun speak(text: String) {
        ttsManager.speak(text)
    }

    fun checkHandwriting(strokes: List<StylusStroke>, targetText: String) {
        viewModelScope.launch {
            _lastCheckResult.value = recognizer.recognizeAndCheck(strokes, targetText)
        }
    }

    /**
     * 若识别结果属于手写识别误差，用户可手动标记为「我其实写对了」
     */
    fun overrideCheckResultAsCorrect() {
        val current = _lastCheckResult.value ?: return
        _lastCheckResult.value = current.copy(
            isMatch = true,
            isUserOverriddenCorrect = true,
            diagnosisMessage = DiagnosisMessage.ManualOverrideCorrect
        )
    }

    fun clearCheckResult() {
        _lastCheckResult.value = null
    }

    fun submitFsrsRating(card: StudyCardEntity, rating: ReviewRating) {
        viewModelScope.launch {
            val check = _lastCheckResult.value
            repository.submitReview(
                card = card,
                rating = rating,
                recognizedText = check?.recognizedText.orEmpty(),
                isExactMatch = check?.isMatch == true
            )
            _lastCheckResult.value = null
            refreshStudyQueue()
        }
    }

    fun importTextDeck(
        rawText: String,
        title: String,
        category: String,
        fileName: String = "",
        localizedContext: Context = getApplication()
    ) {
        val parserStrings = ImportParserStrings(
            untitled = localizedContext.getString(R.string.parser_untitled),
            customDeck = localizedContext.getString(R.string.parser_custom_deck),
            movieImport = localizedContext.getString(R.string.parser_movie_import),
            lrcImport = localizedContext.getString(R.string.parser_lrc_import),
            plainImport = localizedContext.getString(R.string.parser_plain_import),
            jsonImport = localizedContext.getString(R.string.parser_json_import),
            noteMovie = localizedContext.getString(R.string.parser_note_movie),
            noteLrc = localizedContext.getString(R.string.parser_note_lrc)
        )
        val fallbackNewDeck = localizedContext.getString(R.string.parser_custom_deck)
        viewModelScope.launch {
            runCatching {
                repository.importTextAsDeck(
                    rawText = rawText,
                    customTitle = title,
                    category = category,
                    fileName = fileName,
                    parserStrings = parserStrings,
                    defaultDescriptionBuilder = { count ->
                        localizedContext.getString(R.string.repo_default_desc, count)
                    }
                )
            }.onSuccess { (deckId, count) ->
                if (deckId > 0 && count > 0) {
                    _selectedDeckId.value = deckId
                    prefs.saveLastDeckId(deckId)
                    val displayName = title.ifBlank { fileName.substringBeforeLast('.') }.ifBlank { fallbackNewDeck }
                    _statusBanner.value = BannerMessage.ImportSuccess(displayName, count)
                    refreshStudyQueue()
                } else {
                    _statusBanner.value = BannerMessage.ImportEmpty
                }
            }.onFailure { err ->
                _statusBanner.value = BannerMessage.ImportFailed(err.localizedMessage)
            }
        }
    }

    fun deleteCustomDeck(deckId: Long) {
        viewModelScope.launch {
            repository.deleteCustomDeck(deckId)
            if (_selectedDeckId.value == deckId) {
                _selectedDeckId.value = null
                prefs.saveLastDeckId(null)
            }
            refreshStudyQueue()
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
        recognizer.close()
    }
}
