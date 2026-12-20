package com.writeandlearn.app.ui.components

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.StringRes
import com.writeandlearn.app.R
import com.writeandlearn.app.data.recognition.StylusPoint
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.ui.theme.PracticeFontPreset

enum class PaperBackgroundStyle(@StringRes val labelResId: Int) {
    FOUR_LINE_ENGLISH(R.string.paper_four_line),
    RULED_LINE(R.string.paper_ruled),
    DOT_GRID(R.string.paper_dot),
    BLANK(R.string.paper_blank)
}

private const val MIN_POINT_DISTANCE_SQ = 2.25f // 1.5px 最小位移阈值，过滤静止/慢速亚像素抖动
private const val FINISH_POINT_DISTANCE_SQ = 0.25f // 0.5px 收笔补点阈值

/**
 * 历史笔迹离屏位图增量缓存：
 * - 纯追加笔画时仅增量绘制新增部分（O(1)）
 * - 清空/撤销/擦除时复用现有 Bitmap 内存并重绘
 */
private class StrokeBitmapCache {
    private var bitmap: Bitmap? = null
    private var imageBitmap: ImageBitmap? = null
    private var canvas: android.graphics.Canvas? = null
    private var renderedStrokes: List<StylusStroke> = emptyList()

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val segmentPath = Path()

    fun sync(width: Int, height: Int, strokes: List<StylusStroke>): ImageBitmap? {
        if (width <= 0 || height <= 0) return null

        val currentBmp = bitmap
        if (currentBmp == null || currentBmp.width != width || currentBmp.height != height) {
            currentBmp?.recycle()
            val newBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap = newBmp
            imageBitmap = newBmp.asImageBitmap()
            canvas = android.graphics.Canvas(newBmp)
            renderedStrokes = emptyList()
        }

        val targetCanvas = canvas ?: return null
        val targetBmp = bitmap ?: return null

        val prevCount = renderedStrokes.size
        val isPureAppend = strokes.size >= prevCount &&
            (0 until prevCount).all { idx -> strokes[idx] === renderedStrokes[idx] }

        if (isPureAppend) {
            if (strokes.size > prevCount) {
                for (i in prevCount until strokes.size) {
                    val stroke = strokes[i]
                    val colorInt = Color(stroke.colorArgb.toULong()).toArgb()
                    drawStylusStrokeNative(
                        canvas = targetCanvas,
                        strokePaint = strokePaint,
                        fillPaint = fillPaint,
                        path = segmentPath,
                        pts = stroke.points,
                        colorInt = colorInt,
                        baseW = stroke.baseWidthPx
                    )
                }
                renderedStrokes = strokes
            }
        } else {
            targetBmp.eraseColor(android.graphics.Color.TRANSPARENT)
            for (stroke in strokes) {
                val colorInt = Color(stroke.colorArgb.toULong()).toArgb()
                drawStylusStrokeNative(
                    canvas = targetCanvas,
                    strokePaint = strokePaint,
                    fillPaint = fillPaint,
                    path = segmentPath,
                    pts = stroke.points,
                    colorInt = colorInt,
                    baseW = stroke.baseWidthPx
                )
            }
            renderedStrokes = strokes
        }

        return imageBitmap
    }

    fun recycle() {
        bitmap?.recycle()
        bitmap = null
        imageBitmap = null
        canvas = null
        renderedStrokes = emptyList()
    }
}

/**
 * 统一中点二次贝塞尔 + 压感平滑绘制（历史缓存与当前正在书写笔画共用，保证落笔与抬笔零跳变）
 */
private fun drawStylusStrokeNative(
    canvas: android.graphics.Canvas,
    strokePaint: Paint,
    fillPaint: Paint,
    path: Path,
    pts: List<StylusPoint>,
    colorInt: Int,
    baseW: Float
) {
    if (pts.isEmpty()) return

    if (pts.size == 1) {
        val p = pts[0]
        fillPaint.color = colorInt
        val radius = (baseW * (0.45f + p.pressure * 0.85f)) / 2f
        canvas.drawCircle(p.x, p.y, radius, fillPaint)
        return
    }

    strokePaint.color = colorInt

    if (pts.size == 2) {
        val p0 = pts[0]
        val p1 = pts[1]
        val avgPressure = (p0.pressure + p1.pressure) * 0.5f
        strokePaint.strokeWidth = (baseW * (0.42f + avgPressure * 0.95f)).coerceIn(2f, baseW * 1.9f)
        canvas.drawLine(p0.x, p0.y, p1.x, p1.y, strokePaint)
        return
    }

    // >= 3 点：中点二次贝塞尔平滑连接
    var segStartX = pts[0].x
    var segStartY = pts[0].y
    for (i in 1 until pts.size - 1) {
        val p0 = pts[i]
        val p1 = pts[i + 1]
        val midX = (p0.x + p1.x) * 0.5f
        val midY = (p0.y + p1.y) * 0.5f
        val avgPressure = (pts[i - 1].pressure + p0.pressure) * 0.5f
        strokePaint.strokeWidth = (baseW * (0.42f + avgPressure * 0.95f)).coerceIn(2f, baseW * 1.9f)

        path.rewind()
        path.moveTo(segStartX, segStartY)
        path.quadTo(p0.x, p0.y, midX, midY)
        canvas.drawPath(path, strokePaint)

        segStartX = midX
        segStartY = midY
    }

    // 末段收尾到最后一个点
    val lastPrev = pts[pts.size - 2]
    val last = pts[pts.size - 1]
    val tailPressure = (lastPrev.pressure + last.pressure) * 0.5f
    strokePaint.strokeWidth = (baseW * (0.42f + tailPressure * 0.95f)).coerceIn(2f, baseW * 1.9f)
    path.rewind()
    path.moveTo(segStartX, segStartY)
    path.lineTo(last.x, last.y)
    canvas.drawPath(path, strokePaint)
}

/**
 * Galaxy Tab S9 FE 专属 S Pen 压感练字画布
 * 特性：
 * 1. 防手掌误触（stylusOnly = true 时自动忽略手指/手掌，仅响应 S Pen）
 * 2. 4096 级压感笔锋动态粗细 + Historical MotionEvent 90Hz 高频平滑采样 + 亚像素抗抖动过滤
 * 3. 离屏位图增量缓存（O(1) 追加绘制）+ 零重组渲染管线，长文本书写不迟滞
 * 4. S Pen 侧键按住（BUTTON_STYLUS_PRIMARY）或橡皮擦笔头自动瞬时切为橡皮擦
 * 5. 悬停预览（ACTION_HOVER_MOVE）实时显示笔尖光环
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SPenWritingCanvas(
    strokes: List<StylusStroke>,
    onStrokesChanged: (List<StylusStroke>) -> Unit,
    modifier: Modifier = Modifier,
    traceText: String = "",
    traceAlpha: Float = 0.24f,
    traceFontSizeSp: Float = 52f,
    fontPreset: PracticeFontPreset = PracticeFontPreset.HANDWRITTEN_PRINT,
    paperStyle: PaperBackgroundStyle = PaperBackgroundStyle.FOUR_LINE_ENGLISH,
    penColor: Color = Color(0xFF1A2B49),
    baseStrokeWidthPx: Float = 7.5f,
    stylusOnly: Boolean = true,
    eraserMode: Boolean = false
) {
    val context = LocalContext.current
    val resolvedFont = remember(fontPreset) { fontPreset.resolveFontFamily(context) }

    val currentStrokes by rememberUpdatedState(strokes)
    val currentOnStrokesChanged by rememberUpdatedState(onStrokesChanged)
    val currentPenColor by rememberUpdatedState(penColor)
    val currentBaseWidth by rememberUpdatedState(baseStrokeWidthPx)
    val currentStylusOnly by rememberUpdatedState(stylusOnly)
    val currentEraserMode by rememberUpdatedState(eraserMode)

    // 活跃笔画点集使用可变列表，避免每帧列表拷贝；仅通过 activeDrawVersion 触发 Draw 阶段重绘
    val activePoints = remember { ArrayList<StylusPoint>(256) }
    var activeDrawVersion by remember { mutableIntStateOf(0) }
    var hasActiveStroke by remember { mutableStateOf(false) }

    var hoverOffset by remember { mutableStateOf<Offset?>(null) }
    var isSideButtonErasing by remember { mutableStateOf(false) }

    val bitmapCache = remember { StrokeBitmapCache() }
    val activeStrokePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }
    val activeFillPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
    }
    val activePath = remember { Path() }

    DisposableEffect(Unit) {
        onDispose { bitmapCache.recycle() }
    }

    Box(
        modifier = modifier
            .background(Color(0xFFFFFDF7))
            .pointerInteropFilter { event ->
                val toolType = event.getToolType(0)
                val isStylus = toolType == MotionEvent.TOOL_TYPE_STYLUS ||
                    toolType == MotionEvent.TOOL_TYPE_ERASER

                if (currentStylusOnly && !isStylus) {
                    return@pointerInteropFilter false
                }

                val sideButtonPressed = (event.buttonState and MotionEvent.BUTTON_STYLUS_PRIMARY) != 0
                val activeEraser = currentEraserMode || toolType == MotionEvent.TOOL_TYPE_ERASER || sideButtonPressed
                isSideButtonErasing = activeEraser

                when (event.actionMasked) {
                    MotionEvent.ACTION_HOVER_ENTER,
                    MotionEvent.ACTION_HOVER_MOVE -> {
                        hoverOffset = Offset(event.x, event.y)
                        true
                    }
                    MotionEvent.ACTION_HOVER_EXIT -> {
                        hoverOffset = null
                        true
                    }
                    MotionEvent.ACTION_DOWN -> {
                        hoverOffset = null
                        if (activeEraser) {
                            val latestStrokes = currentStrokes
                            val erased = eraseNear(latestStrokes, event.x, event.y, 34f)
                            if (erased.size != latestStrokes.size) {
                                currentOnStrokesChanged(erased)
                            }
                        } else {
                            activePoints.clear()
                            appendFilteredPoint(
                                target = activePoints,
                                rawX = event.x,
                                rawY = event.y,
                                rawPressure = event.pressure,
                                timestampMs = event.eventTime,
                                force = true
                            )
                            hasActiveStroke = true
                            activeDrawVersion++
                        }
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (activeEraser) {
                            val latestStrokes = currentStrokes
                            val erased = eraseNear(latestStrokes, event.x, event.y, 34f)
                            if (erased.size != latestStrokes.size) {
                                currentOnStrokesChanged(erased)
                            }
                        } else {
                            var addedAny = false
                            for (h in 0 until event.historySize) {
                                if (
                                    appendFilteredPoint(
                                        target = activePoints,
                                        rawX = event.getHistoricalX(h),
                                        rawY = event.getHistoricalY(h),
                                        rawPressure = event.getHistoricalPressure(h),
                                        timestampMs = event.getHistoricalEventTime(h)
                                    )
                                ) {
                                    addedAny = true
                                }
                            }
                            if (
                                appendFilteredPoint(
                                    target = activePoints,
                                    rawX = event.x,
                                    rawY = event.y,
                                    rawPressure = event.pressure,
                                    timestampMs = event.eventTime
                                )
                            ) {
                                addedAny = true
                            }
                            if (addedAny) {
                                activeDrawVersion++
                            }
                        }
                        true
                    }
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> {
                        if (!activeEraser && activePoints.isNotEmpty()) {
                            val lastPt = activePoints.last()
                            val dx = event.x - lastPt.x
                            val dy = event.y - lastPt.y
                            if (dx * dx + dy * dy >= FINISH_POINT_DISTANCE_SQ) {
                                appendFilteredPoint(
                                    target = activePoints,
                                    rawX = event.x,
                                    rawY = event.y,
                                    rawPressure = event.pressure,
                                    timestampMs = event.eventTime,
                                    force = true
                                )
                            }
                            val completed = StylusStroke(
                                points = ArrayList(activePoints),
                                colorArgb = currentPenColor.value.toLong(),
                                baseWidthPx = currentBaseWidth
                            )
                            currentOnStrokesChanged(currentStrokes + completed)
                        }
                        activePoints.clear()
                        hasActiveStroke = false
                        isSideButtonErasing = false
                        activeDrawVersion++
                        true
                    }
                    else -> false
                }
            }
    ) {
        // 1. 纸张底纹层（独立 Canvas，书写过程中 0 次重组）
        val lineHeightSp = traceFontSizeSp * 1.85f
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineStepPx = lineHeightSp.sp.toPx().coerceAtLeast(48f)
            val fontHeightPx = traceFontSizeSp.sp.toPx().coerceAtLeast(24f)
            val topPaddingPx = 22.dp.toPx()
            val sideInsetPx = 12.dp.toPx()
            val lineThicknessScale = (baseStrokeWidthPx / 7.5f).coerceIn(0.8f, 1.6f)
            val thinStroke = 1.4f * lineThicknessScale
            val baseStroke = 2.0f * lineThicknessScale

            when (paperStyle) {
                PaperBackgroundStyle.FOUR_LINE_ENGLISH -> {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    var rowTop = topPaddingPx
                    while (rowTop + fontHeightPx * 0.6f < size.height) {
                        val bandTop = rowTop + (lineStepPx - fontHeightPx) * 0.25f
                        val line1 = bandTop + fontHeightPx * 0.10f
                        val line2 = bandTop + fontHeightPx * 0.42f
                        val line3 = bandTop + fontHeightPx * 0.80f
                        val line4 = bandTop + fontHeightPx * 1.06f

                        drawLine(Color(0xFFC5D5E4), Offset(sideInsetPx, line1), Offset(size.width - sideInsetPx, line1), thinStroke)
                        drawLine(Color(0xFFAEC6DC), Offset(sideInsetPx, line2), Offset(size.width - sideInsetPx, line2), thinStroke, pathEffect = dashEffect)
                        drawLine(Color(0xFFE59B9B), Offset(sideInsetPx, line3), Offset(size.width - sideInsetPx, line3), baseStroke)
                        drawLine(Color(0xFFC5D5E4), Offset(sideInsetPx, line4), Offset(size.width - sideInsetPx, line4), thinStroke)
                        rowTop += lineStepPx
                    }
                }
                PaperBackgroundStyle.RULED_LINE -> {
                    var rowTop = topPaddingPx
                    while (rowTop + fontHeightPx * 0.6f < size.height) {
                        val bandTop = rowTop + (lineStepPx - fontHeightPx) * 0.25f
                        val baselineY = bandTop + fontHeightPx * 0.80f
                        drawLine(Color(0xFFD2DCE6), Offset(sideInsetPx, baselineY), Offset(size.width - sideInsetPx, baselineY), baseStroke)
                        rowTop += lineStepPx
                    }
                }
                PaperBackgroundStyle.DOT_GRID -> {
                    val step = (fontHeightPx * 0.52f).coerceIn(28f, 64f)
                    var y = topPaddingPx
                    while (y < size.height - 12f) {
                        var x = sideInsetPx + 8f
                        while (x < size.width - sideInsetPx) {
                            drawCircle(Color(0xFFC7C2B6), radius = 2.0f * lineThicknessScale, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
                PaperBackgroundStyle.BLANK -> Unit
            }
        }

        // 2. 半透明描红字帖层
        if (traceText.isNotBlank() && traceAlpha > 0.01f) {
            Text(
                text = traceText,
                style = TextStyle(
                    fontFamily = resolvedFont,
                    fontStyle = fontPreset.fontStyle,
                    fontWeight = fontPreset.fontWeight,
                    fontSize = traceFontSizeSp.sp,
                    letterSpacing = fontPreset.letterSpacingSp.sp,
                    lineHeight = lineHeightSp.sp,
                    color = Color(0xFF1F2A37).copy(alpha = traceAlpha),
                    textAlign = TextAlign.Start
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            )
        }

        // 3. 离屏缓存历史笔迹 + 实时当前笔画 + 悬停光标（仅在 Draw 阶段读取动态状态）
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 读取版本号以建立 Draw 阶段快照依赖
            @Suppress("UNUSED_VARIABLE")
            val versionTick = activeDrawVersion

            val cachedImage = bitmapCache.sync(
                width = size.width.toInt(),
                height = size.height.toInt(),
                strokes = strokes
            )
            if (cachedImage != null) {
                drawImage(cachedImage)
            }

            if (activePoints.isNotEmpty()) {
                drawStylusStrokeNative(
                    canvas = drawContext.canvas.nativeCanvas,
                    strokePaint = activeStrokePaint,
                    fillPaint = activeFillPaint,
                    path = activePath,
                    pts = activePoints,
                    colorInt = penColor.toArgb(),
                    baseW = baseStrokeWidthPx
                )
            }

            hoverOffset?.let { pos ->
                drawCircle(
                    color = if (isSideButtonErasing) Color(0x88D9534F) else Color(0x661E4E79),
                    radius = if (isSideButtonErasing) 24f else (baseStrokeWidthPx * 1.15f).coerceAtLeast(8f),
                    center = pos
                )
            }
        }

        // 4. 角落状态提示
        if (strokes.isEmpty() && !hasActiveStroke) {
            Text(
                text = stringResource(
                    if (stylusOnly) R.string.canvas_hint_stylus else R.string.canvas_hint_touch
                ),
                fontSize = 12.sp,
                color = Color(0xFF8C867A),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            )
        }
    }
}

internal fun appendFilteredPoint(
    target: MutableList<StylusPoint>,
    rawX: Float,
    rawY: Float,
    rawPressure: Float,
    timestampMs: Long,
    force: Boolean = false
): Boolean {
    val clampedPressure = rawPressure.coerceIn(0.15f, 1.0f)
    if (target.isEmpty() || force) {
        target.add(
            StylusPoint(
                x = rawX,
                y = rawY,
                pressure = clampedPressure,
                timestampMs = timestampMs
            )
        )
        return true
    }

    val prev = target[target.lastIndex]
    val dx = rawX - prev.x
    val dy = rawY - prev.y
    if (dx * dx + dy * dy < MIN_POINT_DISTANCE_SQ) {
        return false
    }

    target.add(
        StylusPoint(
            x = prev.x * 0.25f + rawX * 0.75f,
            y = prev.y * 0.25f + rawY * 0.75f,
            pressure = prev.pressure * 0.35f + clampedPressure * 0.65f,
            timestampMs = timestampMs
        )
    )
    return true
}

internal fun eraseNear(
    strokes: List<StylusStroke>,
    x: Float,
    y: Float,
    radius: Float
): List<StylusStroke> {
    val radiusSq = radius * radius
    val minX = x - radius
    val maxX = x + radius
    val minY = y - radius
    val maxY = y + radius
    return strokes.filterNot { stroke ->
        stroke.points.any { pt ->
            pt.x in minX..maxX && pt.y in minY..maxY &&
                (pt.x - x) * (pt.x - x) + (pt.y - y) * (pt.y - y) <= radiusSq
        }
    }
}
