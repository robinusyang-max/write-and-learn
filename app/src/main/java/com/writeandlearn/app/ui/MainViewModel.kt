package com.writeandlearn.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.writeandlearn.app.data.audio.AccentOption
import com.writeandlearn.app.data.audio.OfflineTtsManager
import com.writeandlearn.app.data.audio.VoiceProfile
import com.writeandlearn.app.data.db.DeckWithCount
import com.writeandlearn.app.data.db.StudyCardEntity
import com.writeandlearn.app.data.prefs.UserPreferences
import com.writeandlearn.app.data.recognition.HandwritingRecognizer
import com.writeandlearn.app.data.recognition.SpellingCheckResult
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.data.repository.StudyRepository
import com.writeandlearn.app.domain.fsrs.ReviewRating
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

enum class AppTab(val title: String) {
    DASHBOARD("首页"),
    TRACING("描红"),
    DICTATION("听写"),
    COPYBOOK("文章"),
    SETTINGS("设置")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudyRepository(application)
    private val prefs = UserPreferences(application)
    val recognizer = HandwritingRecognizer()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val ttsManager = OfflineTtsManager(
        context = application,
        initialVoice = prefs.loadVoiceProfile()
    ) { notice ->
        _statusBanner.value = notice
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
            diagnosisHint = "已人工确认为拼写正确（属于手写识别误差），可放心选择「良好」或「简单」"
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
        fileName: String = ""
    ) {
        viewModelScope.launch {
            runCatching {
                repository.importTextAsDeck(rawText, title, category, fileName)
            }.onSuccess { (deckId, count) ->
                if (deckId > 0 && count > 0) {
                    _selectedDeckId.value = deckId
                    prefs.saveLastDeckId(deckId)
                    val displayName = title.ifBlank { fileName.substringBeforeLast('.') }.ifBlank { "新学习库" }
                    _statusBanner.value = "导入成功：「$displayName」已生成 $count 条离线学习卡片（已置顶到书架首位）"
                    refreshStudyQueue()
                } else {
                    _statusBanner.value = "未解析到有效英文内容，请检查文件格式"
                }
            }.onFailure { err ->
                _statusBanner.value = "导入失败：${err.localizedMessage ?: "未知错误"}"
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
