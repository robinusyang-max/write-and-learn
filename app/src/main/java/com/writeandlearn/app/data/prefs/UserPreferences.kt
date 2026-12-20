package com.writeandlearn.app.data.prefs

import android.content.Context
import com.writeandlearn.app.data.audio.VoiceProfile
import com.writeandlearn.app.i18n.AppLanguage
import com.writeandlearn.app.ui.AppTab
import com.writeandlearn.app.ui.components.PaperBackgroundStyle
import com.writeandlearn.app.ui.components.ToolbarThemeStyle
import com.writeandlearn.app.ui.theme.PracticeFontPreset

/**
 * 轻量本地偏好与学习进度持久化（同步零延迟读取）
 * 记住：字体、页面底纹、字号、笔粗、描红透明度、人声音色、上次停留的页面/文库/卡片进度
 */
class UserPreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("write_and_learn_prefs", Context.MODE_PRIVATE)

    fun loadFontPreset(): PracticeFontPreset {
        val saved = prefs.getString(KEY_FONT_PRESET, null)
        return PracticeFontPreset.entries.firstOrNull { it.name == saved } ?: PracticeFontPreset.HANDWRITTEN_PRINT
    }

    fun saveFontPreset(preset: PracticeFontPreset) {
        prefs.edit().putString(KEY_FONT_PRESET, preset.name).apply()
    }

    fun loadPaperStyle(): PaperBackgroundStyle {
        val saved = prefs.getString(KEY_PAPER_STYLE, null)
        return PaperBackgroundStyle.entries.firstOrNull { it.name == saved } ?: PaperBackgroundStyle.FOUR_LINE_ENGLISH
    }

    fun savePaperStyle(style: PaperBackgroundStyle) {
        prefs.edit().putString(KEY_PAPER_STYLE, style.name).apply()
    }

    fun loadVoiceProfile(): VoiceProfile {
        val saved = prefs.getString(KEY_VOICE_PROFILE, null)
        return VoiceProfile.entries.firstOrNull { it.name == saved } ?: VoiceProfile.FEMALE_YOUNG
    }

    fun saveVoiceProfile(voice: VoiceProfile) {
        prefs.edit().putString(KEY_VOICE_PROFILE, voice.name).apply()
    }

    fun loadToolbarThemeStyle(): ToolbarThemeStyle {
        val saved = prefs.getString(KEY_TOOLBAR_THEME, null)
        return ToolbarThemeStyle.entries.firstOrNull { it.name == saved } ?: ToolbarThemeStyle.STUDIO_TRI_COLOR
    }

    fun saveToolbarThemeStyle(style: ToolbarThemeStyle) {
        prefs.edit().putString(KEY_TOOLBAR_THEME, style.name).apply()
    }

    fun loadStylusOnly(): Boolean = prefs.getBoolean(KEY_STYLUS_ONLY, true)

    fun saveStylusOnly(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STYLUS_ONLY, enabled).apply()
    }

    fun loadTraceAlpha(): Float = prefs.getFloat(KEY_TRACE_ALPHA, 0.24f)

    fun saveTraceAlpha(alpha: Float) {
        prefs.edit().putFloat(KEY_TRACE_ALPHA, alpha).apply()
    }

    fun loadFontSizeSp(): Float = prefs.getFloat(KEY_FONT_SIZE_SP, 48f)

    fun saveFontSizeSp(sizeSp: Float) {
        prefs.edit().putFloat(KEY_FONT_SIZE_SP, sizeSp).apply()
    }

    fun loadStrokeWidthPx(): Float = prefs.getFloat(KEY_STROKE_WIDTH_PX, 7.5f)

    fun saveStrokeWidthPx(widthPx: Float) {
        prefs.edit().putFloat(KEY_STROKE_WIDTH_PX, widthPx).apply()
    }

    fun loadAppLanguage(): AppLanguage =
        AppLanguage.fromPrefTag(prefs.getString(KEY_APP_LANGUAGE, null))

    fun saveAppLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_APP_LANGUAGE, language.prefTag).apply()
    }

    // 记住上次关闭时停留的标签页
    fun loadLastTab(): AppTab {
        val saved = prefs.getString(KEY_LAST_TAB, null)
        return AppTab.entries.firstOrNull { it.name == saved } ?: AppTab.DASHBOARD
    }

    fun saveLastTab(tab: AppTab) {
        prefs.edit().putString(KEY_LAST_TAB, tab.name).apply()
    }

    // 记住上次选中的文库（-1L 表示全部）
    fun loadLastDeckId(): Long? {
        val raw = prefs.getLong(KEY_LAST_DECK_ID, -1L)
        return if (raw <= 0L) null else raw
    }

    fun saveLastDeckId(deckId: Long?) {
        prefs.edit().putLong(KEY_LAST_DECK_ID, deckId ?: -1L).apply()
    }

    // 按「模式(tracing/dictation/copybook) + 文库ID」记住上次学到的具体卡片 ID 与序号
    fun saveCardProgress(mode: String, deckId: Long?, cardId: Long, index: Int) {
        val scopeKey = "${mode}_${deckId ?: 0L}"
        prefs.edit()
            .putLong("progress_card_id_$scopeKey", cardId)
            .putInt("progress_index_$scopeKey", index)
            .apply()
    }

    fun loadSavedCardId(mode: String, deckId: Long?): Long {
        val scopeKey = "${mode}_${deckId ?: 0L}"
        return prefs.getLong("progress_card_id_$scopeKey", -1L)
    }

    fun loadSavedIndex(mode: String, deckId: Long?): Int {
        val scopeKey = "${mode}_${deckId ?: 0L}"
        return prefs.getInt("progress_index_$scopeKey", 0)
    }

    companion object {
        private const val KEY_FONT_PRESET = "font_preset"
        private const val KEY_PAPER_STYLE = "paper_style"
        private const val KEY_VOICE_PROFILE = "voice_profile"
        private const val KEY_TOOLBAR_THEME = "toolbar_theme_style"
        private const val KEY_STYLUS_ONLY = "stylus_only"
        private const val KEY_TRACE_ALPHA = "trace_alpha"
        private const val KEY_FONT_SIZE_SP = "font_size_sp"
        private const val KEY_STROKE_WIDTH_PX = "stroke_width_px"
        private const val KEY_LAST_TAB = "last_tab"
        private const val KEY_LAST_DECK_ID = "last_deck_id"
        private const val KEY_APP_LANGUAGE = "app_language"
    }
}
