package com.writeandlearn.app.ui.dictation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.data.recognition.CharDiffToken
import com.writeandlearn.app.data.recognition.DiffStatus
import com.writeandlearn.app.data.recognition.SpellingCheckResult
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.domain.fsrs.CardState
import com.writeandlearn.app.domain.fsrs.FsrsCardSnapshot
import com.writeandlearn.app.domain.fsrs.FsrsScheduler
import com.writeandlearn.app.domain.fsrs.ReviewRating
import com.writeandlearn.app.ui.MainViewModel
import com.writeandlearn.app.ui.components.FontPickerButton
import com.writeandlearn.app.ui.components.PaperPickerButton
import com.writeandlearn.app.ui.components.SPenWritingCanvas
import com.writeandlearn.app.ui.components.SpeakWithVoiceButton
import com.writeandlearn.app.ui.components.StyledActionPill
import com.writeandlearn.app.ui.tracing.BottomWritingDock
import com.writeandlearn.app.ui.tracing.CompactTextPill
import com.writeandlearn.app.ui.tracing.ProminentPageNavigator
import com.writeandlearn.app.ui.tracing.VerticalMiniDivider

/**
 * 听写工作台（FSRS v4.5 科学记忆曲线驱动）：
 * - 自动按「错词强化 → 初学强化 → 到期复习 → 新学」排序推送，并记住上次停留位置；
 * - 右上角大号醒目翻页器 + 4 种 Piper 人声切换；
 * - 手写判卷逐字红绿高亮标错，明确区分「手写识别误差」与「拼写错误」，支持一键覆盖为写对。
 */
@Composable
fun DictationScreen(viewModel: MainViewModel) {
    val queue by viewModel.studyQueue.collectAsState()
    val selectedDeckId by viewModel.selectedDeckId.collectAsState()
    val reinforceMode by viewModel.reinforceMode.collectAsState()
    val checkResult by viewModel.lastCheckResult.collectAsState()
    val fontPreset by viewModel.fontPreset.collectAsState()
    val paperStyle by viewModel.paperStyle.collectAsState()
    val toolbarThemeStyle by viewModel.toolbarThemeStyle.collectAsState()
    val voiceProfile by viewModel.ttsManager.voiceProfile.collectAsState()
    val stylusOnly by viewModel.stylusOnly.collectAsState()
    val fontSizeSp by viewModel.fontSizeSp.collectAsState()
    val strokeWidthPx by viewModel.strokeWidthPx.collectAsState()
    val traceAlpha by viewModel.traceAlpha.collectAsState()
    val isModelReady by viewModel.recognizer.isModelReady.collectAsState()

    var currentIndex by remember(selectedDeckId, queue) {
        mutableIntStateOf(viewModel.resolveSavedCardIndex("dictation", queue))
    }
    val safeIndex = if (queue.isEmpty()) 0 else currentIndex.coerceIn(0, queue.lastIndex)
    val currentCard = queue.getOrNull(safeIndex)

    LaunchedEffect(selectedDeckId, currentCard?.id, safeIndex) {
        if (currentCard != null) {
            viewModel.saveCardProgress("dictation", currentCard, safeIndex)
        }
    }

    var strokes by remember(currentCard?.id) { mutableStateOf<List<StylusStroke>>(emptyList()) }
    var showAnswer by remember(currentCard?.id) { mutableStateOf(false) }
    var eraserMode by remember { mutableStateOf(false) }

    val inkColors = listOf(
        Color(0xFF1A2B49),
        Color(0xFF1E1E1E),
        Color(0xFF1F5B48),
        Color(0xFFA83232)
    )
    var selectedColor by remember { mutableStateOf(inkColors.first()) }

    if (currentCard == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (reinforceMode) "太棒了！当前没有需要强化的错词" else "本轮科学听写与到期复习已全部完成！",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "FSRS 科学记忆引擎会在下次遗忘临界点自动把到期词推到队列最前。也可前往「首页」切换或导入新学习库。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { viewModel.refreshStudyQueue() }, shape = RoundedCornerShape(10.dp)) {
                Text("刷新学习队列")
            }
        }
        return
    }

    val cardState = CardState.fromCode(currentCard.fsrsState)
    val snapshot = FsrsCardSnapshot(
        state = cardState,
        stability = currentCard.stability,
        difficulty = currentCard.difficulty,
        reps = currentCard.reps,
        lapses = currentCard.lapses,
        lastReviewAtMs = currentCard.lastReviewAtMs,
        dueAtMs = currentCard.dueAtMs
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 中间超大一体式默写纸本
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
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // 第 1 行：听写中文意思 + 科学记忆状态徽章 + 右上角大号醒目翻页
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "听写：${currentCard.translation.ifBlank { "点击下方「朗读发音」听写" }}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        // FSRS 科学记忆状态徽章
                        val (badgeBg, badgeFg, badgeText) = when (cardState) {
                            CardState.RELEARNING -> Triple(
                                Color(0xFFFDECEA), Color(0xFFB71C1C),
                                "错词强化·错${currentCard.lapses}次"
                            )
                            CardState.LEARNING -> Triple(
                                Color(0xFFFFF4E5), Color(0xFFB25E09),
                                "初学巩固"
                            )
                            CardState.REVIEW -> Triple(
                                Color(0xFFE8F4FD), Color(0xFF0D47A1),
                                "科学到期复习"
                            )
                            CardState.NEW -> Triple(
                                Color(0xFFE8F5E9), Color(0xFF1B5E20),
                                "新学"
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        ProminentPageNavigator(
                            currentIndex = safeIndex,
                            totalCount = queue.size,
                            onPrev = {
                                val next = (safeIndex - 1).coerceAtLeast(0)
                                currentIndex = next
                                strokes = emptyList()
                                showAnswer = false
                                viewModel.clearCheckResult()
                                viewModel.saveCardProgress("dictation", queue.getOrNull(next), next)
                            },
                            onNext = {
                                val next = (safeIndex + 1) % queue.size
                                currentIndex = next
                                strokes = emptyList()
                                showAnswer = false
                                viewModel.clearCheckResult()
                                viewModel.saveCardProgress("dictation", queue.getOrNull(next), next)
                            }
                        )
                    }

                    // 第 2 行：未判卷时显示音标/答案；判卷后显示逐字高亮诊断卡
                    if (checkResult != null) {
                        SpellingDiagnosisCard(
                            result = checkResult!!,
                            onOverrideCorrect = { viewModel.overrideCheckResultAsCorrect() }
                        )
                    } else {
                        val subLine = when {
                            showAnswer -> "标准答案：${currentCard.text}" +
                                if (currentCard.exampleSentence.isNotBlank()) "  ·  ${currentCard.exampleSentence}" else ""
                            currentCard.phonetic.isNotBlank() -> "音标：${currentCard.phonetic}（FSRS 科学记忆自动推送，点击「朗读发音」播报）"
                            else -> "已按 FSRS 科学记忆曲线自动排课，请点击「朗读发音」手动播报"
                        }
                        Text(
                            text = subLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (showAnswer) Color(0xFF1F5B48) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 第 3 行：紧凑轻彩全排（竖屏一屏完整显示）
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
                            onSpeak = { viewModel.speak(currentCard.text) },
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
                        if (currentCard.exampleSentence.isNotBlank()) {
                            StyledActionPill(
                                text = "例句",
                                themeStyle = toolbarThemeStyle,
                                compact = true,
                                onClick = { viewModel.speak(currentCard.exampleSentence) }
                            )
                        }
                        StyledActionPill(
                            text = if (showAnswer) "隐藏" else "提示",
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            selected = showAnswer,
                            accent = Color(0xFF564385),
                            onClick = { showAnswer = !showAnswer }
                        )
                        StyledActionPill(
                            text = if (isModelReady) "判卷" else "未就绪",
                            themeStyle = toolbarThemeStyle,
                            compact = true,
                            softTintBg = Color(0xFFE2F3EC),
                            softTintBorder = Color(0xFF8CCAB4),
                            accent = Color(0xFF155E4B),
                            onClick = {
                                if (strokes.isNotEmpty() && isModelReady) {
                                    showAnswer = true
                                    viewModel.checkHandwriting(strokes, currentCard.text)
                                }
                            }
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                // 超大默写纸面（字号、笔粗、页面横线与描红设置完全统一）
                SPenWritingCanvas(
                    strokes = strokes,
                    onStrokesChanged = { strokes = it },
                    traceText = if (showAnswer) currentCard.text else "",
                    traceAlpha = if (showAnswer) traceAlpha.coerceAtLeast(0.14f) else 0f,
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

        // FSRS 四档复习打分条（柔雅书房轻彩风格，与宣纸写字本和谐统一）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val ratingStyles = mapOf(
                ReviewRating.AGAIN to Triple(Color(0xFFFDECEC), Color(0xFFB71C1C), Color(0xFFF2B8B5)),
                ReviewRating.HARD to Triple(Color(0xFFFEF5E6), Color(0xFF9A5504), Color(0xFFF2CFA0)),
                ReviewRating.GOOD to Triple(Color(0xFFE5F4EE), Color(0xFF155E4B), Color(0xFF9ED6C1)),
                ReviewRating.EASY to Triple(Color(0xFFE6F1FC), Color(0xFF154776), Color(0xFFA2C7EB))
            )
            ReviewRating.entries.forEach { rating ->
                val intervalText = FsrsScheduler.previewIntervalLabel(snapshot, rating)
                val (bg, fg, border) = ratingStyles[rating]
                    ?: Triple(Color.White, Color.DarkGray, Color.LightGray)
                Button(
                    onClick = {
                        strokes = emptyList()
                        showAnswer = false
                        viewModel.submitFsrsRating(currentCard, rating)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, border),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = bg,
                        contentColor = fg
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${rating.label}($intervalText)",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
            onClear = {
                strokes = emptyList()
                viewModel.clearCheckResult()
            }
        )
    }
}

/**
 * 判卷逐字诊断卡：
 * - 用红/绿/橙精确标出每一处不同字母与单词，让用户一眼区分「手写识别偏差」还是「拼写错误」；
 * - 若判断为识别偏差，可点击「我其实写对了」一键覆盖。
 */
@Composable
private fun SpellingDiagnosisCard(
    result: SpellingCheckResult,
    onOverrideCorrect: () -> Unit
) {
    val bgColor = when {
        result.isMatch -> Color(0xFFEAF7EF)
        result.isLikelyRecognitionError -> Color(0xFFFFF8E6)
        else -> Color(0xFFFDF0EE)
    }
    val borderColor = when {
        result.isMatch -> Color(0xFF2E7D32).copy(alpha = 0.4f)
        result.isLikelyRecognitionError -> Color(0xFFD68910).copy(alpha = 0.5f)
        else -> Color(0xFFC0392B).copy(alpha = 0.4f)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (result.isMatch) {
                        if (result.isUserOverriddenCorrect) "✓ 已人工确认为正确" else "✓ 识别正确（100%）"
                    } else {
                        "相似度 ${(result.similarity * 100).toInt()}% · ${result.diagnosisHint}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (result.isMatch) Color(0xFF0E4D33) else Color(0xFF8C2D19),
                    modifier = Modifier.weight(1f)
                )
                if (!result.isMatch) {
                    CompactTextPill(
                        text = "我其实写对了",
                        selected = true,
                        accent = Color(0xFF1F5B48),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF1F5B48)
                            )
                        },
                        onClick = onOverrideCorrect
                    )
                }
            }

            if (!result.isMatch) {
                // 行 1：系统识别出的内容（红字标错，删除线标多写）
                Text(
                    text = buildDiffLine(
                        prefix = "系统识别：",
                        tokens = result.recognizedDiff,
                        emptyFallback = "（未识别出有效文字）",
                        isExpectedLine = false
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // 行 2：标准正确拼写（绿字标对，红字标错/漏写）
                Text(
                    text = buildDiffLine(
                        prefix = "标准答案：",
                        tokens = result.expectedDiff,
                        emptyFallback = result.targetText,
                        isExpectedLine = true
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // 行 3：具体出错词明细
                val wrongWords = result.wordDiffs.filter { !it.isMatch }.take(4)
                if (wrongWords.isNotEmpty()) {
                    Text(
                        text = "差异定位：" + wrongWords.joinToString("  |  ") { it.detailHint },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF7B241C),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = "标准答案：${result.targetText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0E4D33)
                )
            }
        }
    }
}

private fun buildDiffLine(
    prefix: String,
    tokens: List<CharDiffToken>,
    emptyFallback: String,
    isExpectedLine: Boolean
): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Color(0xFF333333))) {
        append(prefix)
    }
    if (tokens.isEmpty()) {
        withStyle(SpanStyle(color = Color(0xFFB71C1C))) {
            append(emptyFallback)
        }
        return@buildAnnotatedString
    }
    tokens.forEach { token ->
        when (token.status) {
            DiffStatus.MATCH -> {
                withStyle(SpanStyle(color = Color(0xFF1B5E20))) {
                    append(token.char)
                }
            }
            DiffStatus.WRONG -> {
                withStyle(
                    SpanStyle(
                        color = Color(0xFFC62828),
                        background = Color(0xFFFFCDD2),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(token.char)
                }
            }
            DiffStatus.EXTRA -> {
                withStyle(
                    SpanStyle(
                        color = Color(0xFFC62828),
                        background = Color(0xFFFFCDD2),
                        textDecoration = TextDecoration.LineThrough,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(token.char)
                }
            }
            DiffStatus.MISSING -> {
                withStyle(
                    SpanStyle(
                        color = if (isExpectedLine) Color(0xFFE65100) else Color(0xFFC62828),
                        background = Color(0xFFFFE0B2),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(token.char)
                }
            }
        }
    }
}
