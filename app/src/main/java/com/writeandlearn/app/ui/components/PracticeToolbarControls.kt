package com.writeandlearn.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.R
import com.writeandlearn.app.data.audio.VoiceProfile
import com.writeandlearn.app.ui.theme.PracticeFontPreset

/**
 * 三套可自由切换的按键配色方案（默认：书房三色轻彩胶囊）
 */
enum class ToolbarThemeStyle(
    @StringRes val shortNameResId: Int,
    @StringRes val displayNameResId: Int,
    @StringRes val descriptionResId: Int,
    val previewSwatches: List<Color>
) {
    STUDIO_TRI_COLOR(
        shortNameResId = R.string.theme_studio_short,
        displayNameResId = R.string.theme_studio_full,
        descriptionResId = R.string.theme_studio_desc,
        previewSwatches = listOf(Color(0xFFE4F0FB), Color(0xFFE2F3EC), Color(0xFFFDF0E2))
    ),
    APPLE_PURE_WHITE(
        shortNameResId = R.string.theme_pure_short,
        displayNameResId = R.string.theme_pure_full,
        descriptionResId = R.string.theme_pure_desc,
        previewSwatches = listOf(Color(0xFFFFFFFF), Color(0xFF1D4B75), Color(0xFF236B58))
    ),
    INK_BLUE_BUSINESS(
        shortNameResId = R.string.theme_ink_short,
        displayNameResId = R.string.theme_ink_full,
        descriptionResId = R.string.theme_ink_desc,
        previewSwatches = listOf(Color(0xFF1D4B75), Color(0xFFEBF3FB), Color(0xFFFFFFFF))
    )
}

private data class ButtonVisualSpec(
    val containerColor: Color,
    val contentColor: Color,
    val iconColor: Color,
    val borderColor: Color,
    val dividerColor: Color,
    val elevation: Dp
)

private fun speakVisualSpec(style: ToolbarThemeStyle): ButtonVisualSpec = when (style) {
    ToolbarThemeStyle.STUDIO_TRI_COLOR -> ButtonVisualSpec(
        containerColor = Color(0xFFE4F0FB),
        contentColor = Color(0xFF1A4B7A),
        iconColor = Color(0xFF1A4B7A),
        borderColor = Color(0xFF9AC4E9),
        dividerColor = Color(0xFF9AC4E9),
        elevation = 0.5.dp
    )
    ToolbarThemeStyle.APPLE_PURE_WHITE -> ButtonVisualSpec(
        containerColor = Color(0xFFFFFFFF),
        contentColor = Color(0xFF1E242B),
        iconColor = Color(0xFF1D4B75),
        borderColor = Color(0xFFDCE3EA),
        dividerColor = Color(0xFFE2E8EE),
        elevation = 1.2.dp
    )
    ToolbarThemeStyle.INK_BLUE_BUSINESS -> ButtonVisualSpec(
        containerColor = Color(0xFF1D4B75),
        contentColor = Color(0xFFFFFFFF),
        iconColor = Color(0xFFFFFFFF),
        borderColor = Color(0xFF1D4B75),
        dividerColor = Color(0x66FFFFFF),
        elevation = 1.dp
    )
}

private fun fontVisualSpec(style: ToolbarThemeStyle, expanded: Boolean): ButtonVisualSpec = when (style) {
    ToolbarThemeStyle.STUDIO_TRI_COLOR -> ButtonVisualSpec(
        containerColor = if (expanded) Color(0xFFD2ECE2) else Color(0xFFE2F3EC),
        contentColor = Color(0xFF1C5D4B),
        iconColor = Color(0xFF1C5D4B),
        borderColor = Color(0xFF95D0BA),
        dividerColor = Color.Transparent,
        elevation = 0.5.dp
    )
    ToolbarThemeStyle.APPLE_PURE_WHITE -> ButtonVisualSpec(
        containerColor = Color(0xFFFFFFFF),
        contentColor = Color(0xFF1E242B),
        iconColor = Color(0xFF236B58),
        borderColor = if (expanded) Color(0xFF236B58) else Color(0xFFDCE3EA),
        dividerColor = Color.Transparent,
        elevation = 1.2.dp
    )
    ToolbarThemeStyle.INK_BLUE_BUSINESS -> ButtonVisualSpec(
        containerColor = if (expanded) Color(0xFFDCEBFA) else Color(0xFFEBF3FB),
        contentColor = Color(0xFF1D4B75),
        iconColor = Color(0xFF1D4B75),
        borderColor = Color(0xFFB5D0EB),
        dividerColor = Color.Transparent,
        elevation = 0.5.dp
    )
}

private fun paperVisualSpec(style: ToolbarThemeStyle, expanded: Boolean): ButtonVisualSpec = when (style) {
    ToolbarThemeStyle.STUDIO_TRI_COLOR -> ButtonVisualSpec(
        containerColor = if (expanded) Color(0xFFF9E2CC) else Color(0xFFFDF0E2),
        contentColor = Color(0xFF9A4D1F),
        iconColor = Color(0xFF9A4D1F),
        borderColor = Color(0xFFE8BE96),
        dividerColor = Color.Transparent,
        elevation = 0.5.dp
    )
    ToolbarThemeStyle.APPLE_PURE_WHITE -> ButtonVisualSpec(
        containerColor = Color(0xFFFFFFFF),
        contentColor = Color(0xFF1E242B),
        iconColor = Color(0xFFB85D2B),
        borderColor = if (expanded) Color(0xFFB85D2B) else Color(0xFFDCE3EA),
        dividerColor = Color.Transparent,
        elevation = 1.2.dp
    )
    ToolbarThemeStyle.INK_BLUE_BUSINESS -> ButtonVisualSpec(
        containerColor = if (expanded) Color(0xFFDCEBFA) else Color(0xFFEBF3FB),
        contentColor = Color(0xFF1D4B75),
        iconColor = Color(0xFF1D4B75),
        borderColor = Color(0xFFB5D0EB),
        dividerColor = Color.Transparent,
        elevation = 0.5.dp
    )
}

/**
 * 1. 「朗读」组合美化按键（紧凑 32dp 高度，确保竖屏一排完整显示；下拉仅显示 4 个人名）
 */
@Composable
fun SpeakWithVoiceButton(
    selectedVoice: VoiceProfile,
    themeStyle: ToolbarThemeStyle = ToolbarThemeStyle.STUDIO_TRI_COLOR,
    compact: Boolean = false,
    onSpeak: () -> Unit,
    onSelectVoice: (VoiceProfile) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val spec = speakVisualSpec(themeStyle)
    val primary = MaterialTheme.colorScheme.primary
    val btnHeight = if (compact) 31.dp else 34.dp
    val fontSizeSp = if (compact) 12.5f else 13.5f
    val speakLabel = stringResource(R.string.tool_speak)
    val switchVoiceCd = stringResource(R.string.tool_switch_voice)

    Box {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = spec.containerColor,
            border = BorderStroke(1.dp, spec.borderColor),
            shadowElevation = spec.elevation,
            modifier = Modifier.height(btnHeight)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 9.dp, bottomStart = 9.dp))
                        .clickable(onClick = onSpeak)
                        .padding(start = if (compact) 8.dp else 10.dp, end = if (compact) 6.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = speakLabel,
                        modifier = Modifier.size(if (compact) 14.dp else 16.dp),
                        tint = spec.iconColor
                    )
                    AutoSizeSingleLineText(
                        text = speakLabel,
                        fontWeight = FontWeight.SemiBold,
                        color = spec.contentColor,
                        maxFontSizeSp = fontSizeSp,
                        minFontSizeSp = 10.5f
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(16.dp)
                        .background(spec.dividerColor)
                )

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topEnd = 9.dp, bottomEnd = 9.dp))
                        .clickable { expanded = true }
                        .padding(horizontal = if (compact) 3.dp else 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = switchVoiceCd,
                        modifier = Modifier.size(if (compact) 17.dp else 19.dp),
                        tint = spec.iconColor
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            VoiceProfile.entries.forEach { voice ->
                val isSelected = voice == selectedVoice
                DropdownMenuItem(
                    text = {
                        Text(
                            text = voice.speakerName,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = primary
                            )
                        }
                    } else null,
                    onClick = {
                        onSelectVoice(voice)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * 2. 「字体」下拉按键（下拉直接用 6 种真实字体显示样子，不带中文名称）
 */
@Composable
fun FontPickerButton(
    selectedFont: PracticeFontPreset,
    themeStyle: ToolbarThemeStyle = ToolbarThemeStyle.STUDIO_TRI_COLOR,
    compact: Boolean = false,
    onSelectFont: (PracticeFontPreset) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val spec = fontVisualSpec(themeStyle, expanded)
    val primary = MaterialTheme.colorScheme.primary
    val btnHeight = if (compact) 31.dp else 34.dp
    val fontSizeSp = if (compact) 12.5f else 13.5f
    val fontLabel = stringResource(R.string.tool_font)

    Box {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = spec.containerColor,
            border = BorderStroke(1.dp, spec.borderColor),
            shadowElevation = spec.elevation,
            modifier = Modifier
                .height(btnHeight)
                .clip(RoundedCornerShape(9.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(start = if (compact) 8.dp else 10.dp, end = if (compact) 3.dp else 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TextFields,
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 14.dp else 15.dp),
                    tint = spec.iconColor
                )
                AutoSizeSingleLineText(
                    text = fontLabel,
                    fontWeight = FontWeight.SemiBold,
                    color = spec.contentColor,
                    maxFontSizeSp = fontSizeSp,
                    minFontSizeSp = 10.5f
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 17.dp else 18.dp),
                    tint = spec.iconColor
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            PracticeFontPreset.entries.forEach { preset ->
                val isSelected = preset == selectedFont
                val previewFamily = remember(preset) { preset.resolveFontFamily(context) }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = preset.samplePreview,
                            fontFamily = previewFamily,
                            fontSize = 22.sp,
                            letterSpacing = preset.letterSpacingSp.sp,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = primary
                            )
                        }
                    } else null,
                    onClick = {
                        onSelectFont(preset)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * 3. 「页面」下拉按键（4 种纸张底纹）
 */
@Composable
fun PaperPickerButton(
    selectedPaper: PaperBackgroundStyle,
    themeStyle: ToolbarThemeStyle = ToolbarThemeStyle.STUDIO_TRI_COLOR,
    compact: Boolean = false,
    onSelectPaper: (PaperBackgroundStyle) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val spec = paperVisualSpec(themeStyle, expanded)
    val primary = MaterialTheme.colorScheme.primary
    val btnHeight = if (compact) 31.dp else 34.dp
    val fontSizeSp = if (compact) 12.5f else 13.5f
    val paperLabel = stringResource(R.string.tool_paper)

    Box {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = spec.containerColor,
            border = BorderStroke(1.dp, spec.borderColor),
            shadowElevation = spec.elevation,
            modifier = Modifier
                .height(btnHeight)
                .clip(RoundedCornerShape(9.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(start = if (compact) 8.dp else 10.dp, end = if (compact) 3.dp else 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 13.5.dp else 15.dp),
                    tint = spec.iconColor
                )
                AutoSizeSingleLineText(
                    text = paperLabel,
                    fontWeight = FontWeight.SemiBold,
                    color = spec.contentColor,
                    maxFontSizeSp = fontSizeSp,
                    minFontSizeSp = 10.5f
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 17.dp else 18.dp),
                    tint = spec.iconColor
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            PaperBackgroundStyle.entries.forEach { style ->
                val isSelected = style == selectedPaper
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(style.labelResId),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = primary
                            )
                        }
                    } else null,
                    onClick = {
                        onSelectPaper(style)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * 同系列柔雅辅助胶囊键（支持柔和轻彩、纯白通透、以及紧凑竖屏模式）
 */
@Composable
fun StyledActionPill(
    text: String,
    themeStyle: ToolbarThemeStyle = ToolbarThemeStyle.STUDIO_TRI_COLOR,
    compact: Boolean = false,
    selected: Boolean = false,
    emphasized: Boolean = false,
    softTintBg: Color? = null,
    softTintBorder: Color? = null,
    accent: Color = Color(0xFF236B58),
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    onClick: () -> Unit
) {
    val bgColor: Color
    val fgColor: Color
    val borderColor: Color
    val elevation: Dp

    when {
        emphasized -> {
            val solid = if (themeStyle == ToolbarThemeStyle.INK_BLUE_BUSINESS) Color(0xFF1D4B75) else accent
            bgColor = solid
            fgColor = Color.White
            borderColor = solid
            elevation = 1.dp
        }
        softTintBg != null && themeStyle == ToolbarThemeStyle.STUDIO_TRI_COLOR -> {
            bgColor = softTintBg
            fgColor = accent
            borderColor = softTintBorder ?: accent.copy(alpha = 0.4f)
            elevation = 0.5.dp
        }
        selected -> {
            val selAccent = if (themeStyle == ToolbarThemeStyle.INK_BLUE_BUSINESS) Color(0xFF1D4B75) else accent
            bgColor = selAccent.copy(alpha = 0.13f)
            fgColor = selAccent
            borderColor = selAccent.copy(alpha = 0.48f)
            elevation = 0.5.dp
        }
        else -> {
            bgColor = Color(0xFFFFFFFF)
            fgColor = if (themeStyle == ToolbarThemeStyle.INK_BLUE_BUSINESS) Color(0xFF1D4B75) else Color(0xFF2B3642)
            borderColor = if (themeStyle == ToolbarThemeStyle.INK_BLUE_BUSINESS) Color(0xFFC2D7EC) else Color(0xFFD6DEE6)
            elevation = if (themeStyle == ToolbarThemeStyle.APPLE_PURE_WHITE) 1.2.dp else 0.6.dp
        }
    }

    Surface(
        shape = RoundedCornerShape(9.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = elevation,
        modifier = Modifier
            .height(if (compact) 31.dp else 34.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
        ) {
            leadingIcon?.invoke(fgColor)
            AutoSizeSingleLineText(
                text = text,
                fontWeight = if (emphasized || selected || softTintBg != null) FontWeight.SemiBold else FontWeight.Medium,
                color = fgColor,
                maxFontSizeSp = if (compact) 12.5f else 13.5f,
                minFontSizeSp = 10.5f
            )
        }
    }
}
