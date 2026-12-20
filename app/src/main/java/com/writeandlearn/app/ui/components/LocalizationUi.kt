package com.writeandlearn.app.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.i18n.AppLanguage
import com.writeandlearn.app.i18n.LocalAppLanguage

/**
 * 印地语天城体上下附标（Matra）行高安全冗余：确保 lineHeight >= fontSize * 1.45f
 */
@Composable
fun safeLineHeight(fontSize: TextUnit, defaultLineHeight: TextUnit = TextUnit.Unspecified): TextUnit {
    val isHindi = LocalAppLanguage.current == AppLanguage.HI
    if (!isHindi || !fontSize.isSpecified) return defaultLineHeight
    val minHindi = (fontSize.value * 1.45f).sp
    return if (defaultLineHeight.isSpecified && defaultLineHeight.value >= minHindi.value) {
        defaultLineHeight
    } else {
        minHindi
    }
}

/**
 * 跨语言单行防溢出自适应文本组件：
 * - 默认 maxLines = 1, softWrap = false, Ellipsis 兜底；
 * - 若长语言（如德语/法语/西语）在紧凑控件内发生视觉溢出，自动以 stepSp 步进微缩至 minFontSizeSp；
 * - 切回短语言时自动重置回 maxFontSizeSp，恢复饱满清晰尺寸；
 * - 印地语（hi）自动抬升行高至 1.45x，避免元音附标被裁切。
 */
@Composable
fun AutoSizeSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxFontSizeSp: Float = 13f,
    minFontSizeSp: Float = 10f,
    stepSp: Float = 0.5f
) {
    val currentLanguage = LocalAppLanguage.current
    var currentSizeSp by remember(text, maxFontSizeSp, minFontSizeSp, currentLanguage) {
        mutableFloatStateOf(maxFontSizeSp)
    }
    val lineHeight = if (currentLanguage == AppLanguage.HI) {
        (currentSizeSp * 1.45f).sp
    } else {
        TextUnit.Unspecified
    }

    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = style.copy(
            fontSize = currentSizeSp.sp,
            lineHeight = lineHeight,
            fontWeight = fontWeight ?: style.fontWeight
        ),
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layoutResult ->
            if (layoutResult.hasVisualOverflow && currentSizeSp > minFontSizeSp) {
                currentSizeSp = (currentSizeSp - stepSp).coerceAtLeast(minFontSizeSp)
            }
        }
    )
}
