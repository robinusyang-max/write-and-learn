package com.writeandlearn.app.ui.tracing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.R
import com.writeandlearn.app.data.db.BuiltInDeckLocalizer
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.i18n.LocalAppLanguage
import com.writeandlearn.app.ui.MainViewModel
import com.writeandlearn.app.ui.components.FontPickerButton
import com.writeandlearn.app.ui.components.PaperPickerButton
import com.writeandlearn.app.ui.components.SPenWritingCanvas
import com.writeandlearn.app.ui.components.SpeakWithVoiceButton

/**
 * 描红练字工作台：
 * - 自动记住上次关闭时学到的段落/词条，重新进入直接续学；
 * - 右上角大号醒目 < 1 / 60 > 翻页器；
 * - 支持 4 种离线 Piper 人声、6 种真实字体与 4 种页面底纹下拉选择并自动记忆。
 */
@Composable
fun TracingScreen(viewModel: MainViewModel) {
    val cards by viewModel.activeDeckCards.collectAsState()
    val selectedDeckId by viewModel.selectedDeckId.collectAsState()
    val fontPreset by viewModel.fontPreset.collectAsState()
    val paperStyle by viewModel.paperStyle.collectAsState()
    val toolbarThemeStyle by viewModel.toolbarThemeStyle.collectAsState()
    val voiceProfile by viewModel.ttsManager.voiceProfile.collectAsState()
    val stylusOnly by viewModel.stylusOnly.collectAsState()
    val traceAlpha by viewModel.traceAlpha.collectAsState()
    val fontSizeSp by viewModel.fontSizeSp.collectAsState()
    val strokeWidthPx by viewModel.strokeWidthPx.collectAsState()

    val activeLanguage = LocalAppLanguage.current
    val localizedContext = LocalContext.current

    var currentIndex by remember(selectedDeckId, cards) {
        mutableIntStateOf(viewModel.resolveSavedCardIndex("tracing", cards))
    }
    val safeIndex = if (cards.isEmpty()) 0 else currentIndex.coerceIn(0, cards.lastIndex)
    val rawCard = cards.getOrNull(safeIndex)
    val currentCard = rawCard?.let { BuiltInDeckLocalizer.localizeCard(it, activeLanguage, localizedContext) }

    LaunchedEffect(selectedDeckId, currentCard?.id, safeIndex) {
        if (currentCard != null) {
            viewModel.saveCardProgress("tracing", currentCard, safeIndex)
        }
    }

    var customPracticeText by remember { mutableStateOf("") }
    val activeText = customPracticeText.ifBlank {
        currentCard?.let { "${it.text}   ${it.text}\n${it.exampleSentence}" }
            ?: "Aa Bb Cc Dd Ee Ff Gg\nPractice makes progress."
    }

    var strokes by remember { mutableStateOf<List<StylusStroke>>(emptyList()) }
    var eraserMode by remember { mutableStateOf(false) }
    var showFineTuneBar by remember { mutableStateOf(false) }

    val inkColors = listOf(
        Color(0xFF1A2B49),
        Color(0xFF1E1E1E),
        Color(0xFF1F5B48),
        Color(0xFFA83232)
    )
    var selectedColor by remember { mutableStateOf(inkColors.first()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 中间超大一体式纸本写字区
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFDF7),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 第 1 行：描红词条 + 右上角大号醒目翻页
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentCard?.let {
                                stringResource(R.string.tracing_header_format, it.text, it.phonetic)
                            } ?: stringResource(R.string.tracing_header_free),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (cards.isNotEmpty()) {
                            ProminentPageNavigator(
                                currentIndex = safeIndex,
                                totalCount = cards.size,
                                onPrev = {
                                    val next = (safeIndex - 1).coerceAtLeast(0)
                                    currentIndex = next
                                    strokes = emptyList()
                                    viewModel.saveCardProgress("tracing", cards.getOrNull(next), next)
                                },
                                onNext = {
                                    val next = (safeIndex + 1) % cards.size
                                    currentIndex = next
                                    strokes = emptyList()
                                    viewModel.saveCardProgress("tracing", cards.getOrNull(next), next)
                                }
                            )
                        }
                    }

                    // 第 2 行：通用释义
                    val meaningText = currentCard?.translation?.ifBlank {
                        stringResource(R.string.tracing_default_hint)
                    } ?: stringResource(R.string.tracing_free_hint)
                    Text(
                        text = stringResource(R.string.meaning_label_format, meaningText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 第 3 行：统一三枚美化核心按键（朗读含 4 种人名 | 字体直接预览 6 种样式 | 页面 4 种底纹）
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpeakWithVoiceButton(
                            selectedVoice = voiceProfile,
                            themeStyle = toolbarThemeStyle,
                            onSpeak = { viewModel.speak(currentCard?.text ?: activeText) },
                            onSelectVoice = { viewModel.setVoiceProfile(it) }
                        )
                        FontPickerButton(
                            selectedFont = fontPreset,
                            themeStyle = toolbarThemeStyle,
                            onSelectFont = { viewModel.setFontPreset(it) }
                        )
                        PaperPickerButton(
                            selectedPaper = paperStyle,
                            themeStyle = toolbarThemeStyle,
                            onSelectPaper = { viewModel.setPaperStyle(it) }
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                // 超大书写区域
                SPenWritingCanvas(
                    strokes = strokes,
                    onStrokesChanged = { strokes = it },
                    traceText = activeText,
                    traceAlpha = traceAlpha,
                    traceFontSizeSp = fontSizeSp,
                    fontPreset = fontPreset,
                    paperStyle = paperStyle,
                    penColor = selectedColor,
                    baseStrokeWidthPx = strokeWidthPx,
                    stylusOnly = stylusOnly,
                    eraserMode = eraserMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        // 点击底部微调按钮才展开的参数浮条
        AnimatedVisibility(visible = showFineTuneBar) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.tune_alpha_format, (traceAlpha * 100).toInt()),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Slider(value = traceAlpha, onValueChange = { viewModel.setTraceAlpha(it) }, valueRange = 0f..0.6f)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.tune_size_format, fontSizeSp.toInt()),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Slider(value = fontSizeSp, onValueChange = { viewModel.setFontSizeSp(it) }, valueRange = 28f..78f)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.tune_stroke_format, strokeWidthPx.toInt()),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Slider(value = strokeWidthPx, onValueChange = { viewModel.setStrokeWidthPx(it) }, valueRange = 3f..16f)
                    }
                    OutlinedTextField(
                        value = customPracticeText,
                        onValueChange = { customPracticeText = it },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.tune_custom_placeholder),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }
        }

        // 底部圆润工具底栏
        BottomWritingDock(
            inkColors = inkColors,
            selectedColor = selectedColor,
            eraserMode = eraserMode,
            canUndo = strokes.isNotEmpty(),
            showTuneActive = showFineTuneBar,
            onSelectColor = {
                eraserMode = false
                selectedColor = it
            },
            onToggleEraser = { eraserMode = !eraserMode },
            onUndo = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) },
            onClear = { strokes = emptyList() },
            onToggleTune = { showFineTuneBar = !showFineTuneBar }
        )
    }
}

/**
 * 醒目大号翻页胶囊控件（<  1 / 60  >），适配 S Pen 与手指快速精准点按
 */
@Composable
internal fun ProminentPageNavigator(
    currentIndex: Int,
    totalCount: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val canPrev = currentIndex > 0
    val canNext = totalCount > 1
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (canPrev) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        else Color.Transparent
                    )
                    .clickable(enabled = canPrev, onClick = onPrev),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.nav_prev),
                    modifier = Modifier.size(30.dp),
                    tint = if (canPrev) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                )
            }

            Text(
                text = "${currentIndex + 1} / $totalCount",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (canNext) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        else Color.Transparent
                    )
                    .clickable(enabled = canNext, onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.nav_next),
                    modifier = Modifier.size(30.dp),
                    tint = if (canNext) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                )
            }
        }
    }
}

@Composable
internal fun CompactTextPill(
    text: String,
    selected: Boolean,
    accent: Color = MaterialTheme.colorScheme.primary,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.5f)) else null,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            leadingIcon?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun VerticalMiniDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(16.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
internal fun BottomWritingDock(
    inkColors: List<Color>,
    selectedColor: Color,
    eraserMode: Boolean,
    canUndo: Boolean,
    showTuneActive: Boolean,
    onSelectColor: (Color) -> Unit,
    onToggleEraser: () -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onToggleTune: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            inkColors.forEach { color ->
                val isSelected = !eraserMode && selectedColor == color
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) color.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable { onSelectColor(color) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                shape = CircleShape
                            )
                    )
                }
            }

            val eraserCd = stringResource(R.string.dock_eraser)
            DockCircleIconButton(
                selected = eraserMode,
                onClick = onToggleEraser,
                contentDescription = eraserCd
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = eraserCd, modifier = Modifier.size(19.dp))
            }

            val undoCd = stringResource(R.string.dock_undo)
            DockCircleIconButton(
                enabled = canUndo,
                selected = false,
                onClick = onUndo,
                contentDescription = undoCd
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = undoCd, modifier = Modifier.size(19.dp))
            }

            val clearCd = stringResource(R.string.dock_clear)
            DockCircleIconButton(
                enabled = canUndo,
                selected = false,
                onClick = onClear,
                contentDescription = clearCd
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = clearCd, modifier = Modifier.size(19.dp))
            }

            if (onToggleTune != null) {
                val tuneCd = stringResource(R.string.dock_tune)
                DockCircleIconButton(
                    selected = showTuneActive,
                    onClick = onToggleTune,
                    contentDescription = tuneCd
                ) {
                    Icon(Icons.Default.Tune, contentDescription = tuneCd, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun DockCircleIconButton(
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    contentDescription: String,
    icon: @Composable () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = when {
            selected -> Color(0xFFE4F0FB)
            else -> Color(0xFFF7F4ED)
        },
        border = BorderStroke(
            0.8.dp,
            if (selected) Color(0xFF8DBCE6) else Color(0xFFE2DDD1)
        ),
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}
