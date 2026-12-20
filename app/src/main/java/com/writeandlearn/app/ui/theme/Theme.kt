package com.writeandlearn.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.i18n.AppLanguage
import com.writeandlearn.app.i18n.LocalAppLanguage

// 温润纸感书房配色：低饱和暖白画布 + 纯白浮层卡片 + 墨蓝主色 + 松绿辅助
private val PaperLightColors = lightColorScheme(
    primary = Color(0xFF1D4B75),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE1EDF8),
    onPrimaryContainer = Color(0xFF0D2B48),
    secondary = Color(0xFF236B58),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDF1EA),
    onSecondaryContainer = Color(0xFF0C382B),
    tertiary = Color(0xFFB85D2B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFBE7DC),
    onTertiaryContainer = Color(0xFF4F2108),
    background = Color(0xFFF6F3EC),
    onBackground = Color(0xFF1E242B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E242B),
    surfaceVariant = Color(0xFFEDE8DC),
    onSurfaceVariant = Color(0xFF666E78),
    outline = Color(0xFFE0D9CB),
    outlineVariant = Color(0xFFEBE5DA)
)

/**
 * 视觉层级规范：
 * - 项目标题、功能性文字、按钮标签：保持饱满清晰尺寸，操作明确不费眼
 * - 介绍性、说明性文字（bodyMedium / bodySmall / labelSmall）：统一缩小并柔化对比度，突出主次层级
 */
private val PaperTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold
    ),
    headlineSmall = TextStyle(
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal
    ),
    // 介绍性/说明性正文缩小，视觉更精致
    bodyMedium = TextStyle(
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    ),
    // 功能性按键标签保持现有清晰大小
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

private val PaperShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private fun TextStyle.withHindiLineHeight(): TextStyle {
    if (!fontSize.isSpecified) return this
    val minHindi = (fontSize.value * 1.45f).sp
    val adjusted = if (lineHeight.isSpecified && lineHeight.value >= minHindi.value) lineHeight else minHindi
    return copy(lineHeight = adjusted)
}

private val HindiTypography = PaperTypography.copy(
    headlineMedium = PaperTypography.headlineMedium.withHindiLineHeight(),
    headlineSmall = PaperTypography.headlineSmall.withHindiLineHeight(),
    titleLarge = PaperTypography.titleLarge.withHindiLineHeight(),
    titleMedium = PaperTypography.titleMedium.withHindiLineHeight(),
    titleSmall = PaperTypography.titleSmall.withHindiLineHeight(),
    bodyLarge = PaperTypography.bodyLarge.withHindiLineHeight(),
    bodyMedium = PaperTypography.bodyMedium.withHindiLineHeight(),
    bodySmall = PaperTypography.bodySmall.withHindiLineHeight(),
    labelLarge = PaperTypography.labelLarge.withHindiLineHeight(),
    labelMedium = PaperTypography.labelMedium.withHindiLineHeight(),
    labelSmall = PaperTypography.labelSmall.withHindiLineHeight()
)

@Composable
fun WriteAndLearnTheme(content: @Composable () -> Unit) {
    val activeTypography = if (LocalAppLanguage.current == AppLanguage.HI) HindiTypography else PaperTypography
    MaterialTheme(
        colorScheme = PaperLightColors,
        typography = activeTypography,
        shapes = PaperShapes,
        content = content
    )
}
