package com.writeandlearn.app.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.annotation.StringRes
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.writeandlearn.app.R
import java.util.concurrent.ConcurrentHashMap

/**
 * 6 种精选英文练字字体（全部内置 SIL OFL 开源 .ttf 真实字体文件）：
 * - 1 种标准印刷体：Andika（国际公认英语教学四线三格标准体）
 * - 5 种常见手写体：Patrick Hand / Kalam / Caveat / Dancing Script / Indie Flower
 */
enum class PracticeFontPreset(
    val id: String,
    @StringRes val displayNameResId: Int,
    val samplePreview: String,
    @StringRes val subtitleResId: Int,
    val assetFileName: String,
    val fallbackFamily: FontFamily,
    val fontStyle: FontStyle = FontStyle.Normal,
    val fontWeight: FontWeight = FontWeight.Normal,
    val letterSpacingSp: Float = 1.2f
) {
    STANDARD_PRINT(
        id = "standard_print",
        displayNameResId = R.string.font_standard_name,
        samplePreview = "Aa Bb Cc",
        subtitleResId = R.string.font_standard_sub,
        assetFileName = "fonts/Andika-Regular.ttf",
        fallbackFamily = FontFamily.SansSerif,
        letterSpacingSp = 1.2f
    ),
    HANDWRITTEN_PRINT(
        id = "handwritten_print",
        displayNameResId = R.string.font_handwritten_name,
        samplePreview = "Aa Bb Cc",
        subtitleResId = R.string.font_handwritten_sub,
        assetFileName = "fonts/PatrickHand-Regular.ttf",
        fallbackFamily = FontFamily.SansSerif,
        letterSpacingSp = 1.4f
    ),
    NATURAL_PEN(
        id = "natural_pen",
        displayNameResId = R.string.font_natural_name,
        samplePreview = "Aa Bb Cc",
        subtitleResId = R.string.font_natural_sub,
        assetFileName = "fonts/Kalam-Regular.ttf",
        fallbackFamily = FontFamily.Serif,
        letterSpacingSp = 1.2f
    ),
    CASUAL_HAND(
        id = "casual_hand",
        displayNameResId = R.string.font_casual_name,
        samplePreview = "Aa Bb Cc",
        subtitleResId = R.string.font_casual_sub,
        assetFileName = "fonts/Caveat-Regular.ttf",
        fallbackFamily = FontFamily.Cursive,
        letterSpacingSp = 1.0f
    ),
    CURSIVE_SCRIPT(
        id = "cursive_script",
        displayNameResId = R.string.font_cursive_name,
        samplePreview = "Aa Bb Cc",
        subtitleResId = R.string.font_cursive_sub,
        assetFileName = "fonts/DancingScript-Regular.ttf",
        fallbackFamily = FontFamily.Cursive,
        letterSpacingSp = 0.8f
    ),
    NOTEBOOK_HAND(
        id = "notebook_hand",
        displayNameResId = R.string.font_notebook_name,
        samplePreview = "Aa Bb Cc",
        subtitleResId = R.string.font_notebook_sub,
        assetFileName = "fonts/IndieFlower-Regular.ttf",
        fallbackFamily = FontFamily.SansSerif,
        letterSpacingSp = 1.4f
    );

    fun resolveFontFamily(context: Context): FontFamily {
        return fontCache.getOrPut(assetFileName) {
            runCatching {
                val tf = Typeface.createFromAsset(context.assets, assetFileName)
                FontFamily(tf)
            }.getOrElse { fallbackFamily }
        }
    }

    companion object {
        private val fontCache = ConcurrentHashMap<String, FontFamily>()
    }
}
