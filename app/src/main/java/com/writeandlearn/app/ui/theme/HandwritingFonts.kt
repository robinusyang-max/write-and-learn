package com.writeandlearn.app.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import java.util.concurrent.ConcurrentHashMap

/**
 * 6 种精选英文练字字体（全部内置 SIL OFL 开源 .ttf 真实字体文件）：
 * - 1 种标准印刷体：Andika（国际公认英语教学四线三格标准体）
 * - 5 种常见手写体：Patrick Hand / Kalam / Caveat / Dancing Script / Indie Flower
 */
enum class PracticeFontPreset(
    val id: String,
    val displayName: String,
    val samplePreview: String,
    val subtitle: String,
    val assetFileName: String,
    val fallbackFamily: FontFamily,
    val fontStyle: FontStyle = FontStyle.Normal,
    val fontWeight: FontWeight = FontWeight.Normal,
    val letterSpacingSp: Float = 1.2f
) {
    STANDARD_PRINT(
        id = "standard_print",
        displayName = "标准印刷体",
        samplePreview = "Aa Bb Cc",
        subtitle = "Andika 国际标准教学印刷体，单层 a/g 清晰规范",
        assetFileName = "fonts/Andika-Regular.ttf",
        fallbackFamily = FontFamily.SansSerif,
        letterSpacingSp = 1.2f
    ),
    HANDWRITTEN_PRINT(
        id = "handwritten_print",
        displayName = "手写印刷体",
        samplePreview = "Aa Bb Cc",
        subtitle = "Patrick Hand 日常工整英文手写体，笔画独立易临摹",
        assetFileName = "fonts/PatrickHand-Regular.ttf",
        fallbackFamily = FontFamily.SansSerif,
        letterSpacingSp = 1.4f
    ),
    NATURAL_PEN(
        id = "natural_pen",
        displayName = "自然钢笔体",
        samplePreview = "Aa Bb Cc",
        subtitle = "Kalam 微倾流畅手写笔记体，日常英文书写提速推荐",
        assetFileName = "fonts/Kalam-Regular.ttf",
        fallbackFamily = FontFamily.Serif,
        letterSpacingSp = 1.2f
    ),
    CASUAL_HAND(
        id = "casual_hand",
        displayName = "随性手写体",
        samplePreview = "Aa Bb Cc",
        subtitle = "Caveat 现代自然手写连贯风格，轻松耐看",
        assetFileName = "fonts/Caveat-Regular.ttf",
        fallbackFamily = FontFamily.Cursive,
        letterSpacingSp = 1.0f
    ),
    CURSIVE_SCRIPT(
        id = "cursive_script",
        displayName = "优雅连笔体",
        samplePreview = "Aa Bb Cc",
        subtitle = "Dancing Script 经典英文花体连笔，行云流水",
        assetFileName = "fonts/DancingScript-Regular.ttf",
        fallbackFamily = FontFamily.Cursive,
        letterSpacingSp = 0.8f
    ),
    NOTEBOOK_HAND(
        id = "notebook_hand",
        displayName = "清秀手账体",
        samplePreview = "Aa Bb Cc",
        subtitle = "Indie Flower 轻快圆润英文手账体，清爽活泼",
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
