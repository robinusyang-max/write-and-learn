package com.writeandlearn.app.ui.copybook

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.writeandlearn.app.R
import com.writeandlearn.app.data.db.BuiltInDeckLocalizer
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.i18n.LocalAppLanguage
import com.writeandlearn.app.ui.MainViewModel
import com.writeandlearn.app.ui.components.FontPickerButton
import com.writeandlearn.app.ui.components.PaperPickerButton
import com.writeandlearn.app.ui.components.SPenWritingCanvas
import com.writeandlearn.app.ui.components.SpeakWithVoiceButton
import com.writeandlearn.app.ui.components.StyledActionPill
import com.writeandlearn.app.ui.tracing.BottomWritingDock
import com.writeandlearn.app.ui.tracing.ProminentPageNavigator
import com.writeandlearn.app.ui.tracing.VerticalMiniDivider

/**
 * 文章/电影台词抄写本：
 * - 自动记住上次关闭时抄写到的段落，重新进入直接续写；
 * - 右上角大号醒目 < 1 / 60 > 翻页器 + 4 种人声切换；
 * - 字号、笔粗、描红透明度、字体、页面横线与描红设置完全统一。
 */
@Composable
fun CopybookScreen(
    viewModel: MainViewModel,
    onOpenImport: () -> Unit
) {
    val cards by viewModel.activeDeckCards.collectAsState()
    val selectedDeckId by viewModel.selectedDeckId.collectAsState()
    val fontPreset by viewModel.fontPreset.collectAsState()
    val paperStyle by viewModel.paperStyle.collectAsState()
    val toolbarThemeStyle by viewModel.toolbarThemeStyle.collectAsState()
    val voiceProfile by viewModel.ttsManager.voiceProfile.collectAsState()
    val stylusOnly by viewModel.stylusOnly.collectAsState()
    val fontSizeSp by viewModel.fontSizeSp.collectAsState()
    val strokeWidthPx by viewModel.strokeWidthPx.collectAsState()
    val traceAlpha by viewModel.traceAlpha.collectAsState()

    val activeLanguage = LocalAppLanguage.current
    val localizedContext = LocalContext.current

    var selectedIndex by remember(selectedDeckId, cards) {
        mutableIntStateOf(viewModel.resolveSavedCardIndex("copybook", cards))
    }
    val safeIndex = if (cards.isEmpty()) 0 else selectedIndex.coerceIn(0, cards.lastIndex)
    val rawCard = cards.getOrNull(safeIndex)
    val activeCard = rawCard?.let { BuiltInDeckLocalizer.localizeCard(it, activeLanguage, localizedContext) }

    LaunchedEffect(selectedDeckId, activeCard?.id, safeIndex) {
        if (activeCard != null) {
            viewModel.saveCardProgress("copybook", activeCard, safeIndex)
        }
    }

    var strokes by remember(activeCard?.id) { mutableStateOf<List<StylusStroke>>(emptyList()) }
    var showTraceGuide by remember { mutableStateOf(true) }
    var showSentenceDrawer by remember { mutableStateOf(false) }
    var eraserMode by remember { mutableStateOf(false) }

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
        // 中间超大一体式文章抄写纸本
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
                    // 第 1 行：当前句子 + 右上角大号醒目翻页
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeCard?.let {
                                stringResource(R.string.copybook_header_format, it.text)
                            } ?: stringResource(R.string.copybook_empty_header),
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
                                    selectedIndex = next
                                    strokes = emptyList()
                                    viewModel.saveCardProgress("copybook", cards.getOrNull(next), next)
                                },
                                onNext = {
                                    val next = (safeIndex + 1) % cards.size
                                    selectedIndex = next
                                    strokes = emptyList()
                                    viewModel.saveCardProgress("copybook", cards.getOrNull(next), next)
                                }
                            )
                        }
                    }

                    // 第 2 行：通用释义
                    val importHint = stringResource(R.string.copybook_import_hint)
                    Text(
                        text = activeCard?.translation?.takeIf { it.isNotBlank() }?.let {
                            stringResource(R.string.meaning_label_format, it)
                        } ?: importHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 第 3 行：紧凑轻彩全排（竖屏一屏完整显示，无刺眼实心色）
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpeakWithVoiceButton(
                            selectedVoice = voiceProfile,
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            onSpeak = { activeCard?.let { viewModel.speak(it.text) } },
                            onSelectVoice = { viewModel.setVoiceProfile(it) }
                        )
                        FontPickerButton(
                            selectedFont = fontPreset,
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            onSelectFont = { viewModel.setFontPreset(it) }
                        )
                        PaperPickerButton(
                            selectedPaper = paperStyle,
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            onSelectPaper = { viewModel.setPaperStyle(it) }
                        )
                        VerticalMiniDivider()
                        StyledActionPill(
                            text = if (showSentenceDrawer) {
                                stringResource(R.string.tool_collapse)
                            } else {
                                stringResource(R.string.tool_list_count, cards.size)
                            },
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            selected = showSentenceDrawer,
                            accent = Color(0xFF564385),
                            onClick = { showSentenceDrawer = !showSentenceDrawer }
                        )
                        StyledActionPill(
                            text = stringResource(R.string.tool_import_short),
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            softTintBg = Color(0xFFE6F3F4),
                            softTintBorder = Color(0xFFA2D2D6),
                            accent = Color(0xFF195B63),
                            leadingIcon = { iconTint ->
                                Icon(
                                    imageVector = Icons.Default.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.5.dp),
                                    tint = iconTint
                                )
                            },
                            onClick = onOpenImport
                        )
                        StyledActionPill(
                            text = stringResource(if (showTraceGuide) R.string.tool_guide_on else R.string.tool_guide_off),
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            selected = showTraceGuide,
                            softTintBg = if (showTraceGuide) Color(0xFFF1ECF8) else null,
                            softTintBorder = if (showTraceGuide) Color(0xFFCBBCE6) else null,
                            accent = Color(0xFF564385),
                            onClick = { showTraceGuide = !showTraceGuide }
                        )
                    }
                }

                // 可展开句卡目录
                AnimatedVisibility(visible = showSentenceDrawer) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsIndexed(cards, key = { _, item -> item.id }) { index, rawItem ->
                                val card = BuiltInDeckLocalizer.localizeCard(rawItem, activeLanguage, localizedContext)
                                val isSelected = index == safeIndex
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedIndex = index
                                            strokes = emptyList()
                                            showSentenceDrawer = false
                                            viewModel.saveCardProgress("copybook", rawItem, index)
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}. ${card.text}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (card.translation.isNotBlank()) {
                                            Text(
                                                text = card.translation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(0.55f, fill = false)
                                                    .padding(start = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                // 超大抄写纸面
                SPenWritingCanvas(
                    strokes = strokes,
                    onStrokesChanged = { strokes = it },
                    traceText = if (showTraceGuide) activeCard?.text.orEmpty() else "",
                    traceAlpha = if (showTraceGuide) traceAlpha else 0f,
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

        // 底部统一圆润工具底栏
        BottomWritingDock(
            inkColors = inkColors,
            selectedColor = selectedColor,
            eraserMode = eraserMode,
            canUndo = strokes.isNotEmpty(),
            showTuneActive = false,
            onSelectColor = {
                eraserMode = false
                selectedColor = it
            },
            onToggleEraser = { eraserMode = !eraserMode },
            onUndo = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) },
            onClear = { strokes = emptyList() }
        )
    }
}
