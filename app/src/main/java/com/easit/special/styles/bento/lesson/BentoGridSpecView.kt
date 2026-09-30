package com.easit.special.styles.bento.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.styles.bento.BentoColors
import com.easit.special.styles.bento.BentoDashboardGrid
import com.easit.special.styles.bento.BentoGeometry
import com.easit.special.styles.bento.BentoGridState
import com.easit.special.styles.bento.BentoOrigin
import com.easit.special.styles.bento.BentoSpacing
import com.easit.special.styles.bento.BentoType
import com.easit.special.styles.bento.LocalBentoStyle
import kotlin.math.roundToInt

// The overlay's timeline, in ms of motion time. Everything is drawn from one clock,
// so slow motion slows the whole spec down together.
private const val ScrimEnd = 250f
private const val ColumnsStart = 150f
private const val RowsStart = 450f
private const val GuttersStart = 950f
private const val SpansStart = 1050f
private const val StepPerCell = 70f
private const val MarkMillis = 420f

/**
 * The live dashboard with its layout spec drawn over it in annotation blue: column
 * bands, row lines, the gutter, every tile's span and the corner radius, animating
 * in like a designer marking up a handoff. Tap anywhere to replay it; the tiles and
 * the span labels both ripple out from where you tapped.
 */
@Composable
fun BentoGridSpecView(state: BentoGridState, modifier: Modifier = Modifier) {
    var origin by remember { mutableStateOf<BentoOrigin>(BentoOrigin.TopStart) }
    var run by remember { mutableIntStateOf(0) }
    val clock = remember(run) { Animatable(0f) }
    val scale = LocalMotionScale.current
    val measurer = rememberTextMeasurer()
    val style = LocalBentoStyle.current

    LaunchedEffect(run) {
        state.replay(origin)
        val total = SpansStart + 12 * StepPerCell + MarkMillis
        clock.animateTo(total, tween((total * scale).roundToInt(), easing = LinearEasing))
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(
            "TAP THE GRID TO DRAW IT AGAIN",
            style = BentoType.Caption.copy(color = BentoColors.Spec),
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = BentoSpacing.S),
        )
        Spacer(Modifier.height(36.dp))
        Box(
            Modifier
                .padding(horizontal = BentoSpacing.Gutter)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        origin = BentoOrigin.Point(tap)
                        run++
                    }
                },
        ) {
            BentoDashboardGrid(state)
            Canvas(Modifier.matchParentSize()) {
                val geometry = state.geometry ?: return@Canvas
                drawSpec(geometry, clock.value, origin, style.radius.toPx(), measurer)
            }
        }
        Spacer(Modifier.height(BentoSpacing.Huge))
    }
}

private fun phase(time: Float, start: Float, length: Float = MarkMillis) =
    FastOutSlowInEasing.transform(((time - start) / length).coerceIn(0f, 1f))

private fun DrawScope.drawSpec(g: BentoGeometry, time: Float, origin: BentoOrigin, radius: Float, measurer: TextMeasurer) {
    val spec = BentoColors.Spec
    val line = 1.dp.toPx()
    val pitchX = g.cellWidth + g.gap
    val pitchY = g.rowHeight + g.gap

    // 1 · Quiet the design so the spec reads.
    drawRect(BentoColors.Page.copy(alpha = 0.62f * phase(time, 0f, ScrimEnd)), Offset(-g.gap, -g.gap), Size(g.width + g.gap * 2, g.height + g.gap * 2))

    // 2 · Column bands, growing down one after another.
    for (c in 0 until g.columns) {
        val p = phase(time, ColumnsStart + c * 70f, 600f)
        if (p <= 0f) continue
        val x = c * pitchX
        drawRect(spec.copy(alpha = 0.07f), Offset(x, 0f), Size(g.cellWidth, g.height * p))
        drawLine(spec.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, g.height * p), line)
        drawLine(spec.copy(alpha = 0.5f), Offset(x + g.cellWidth, 0f), Offset(x + g.cellWidth, g.height * p), line)
    }
    // Column width, measured above the first column.
    phase(time, ColumnsStart + 300f).let { p ->
        if (p > 0f) {
            val y = -10.dp.toPx()
            dimension(Offset(0f, y), Offset(g.cellWidth, y), p)
            label(measurer, "COL ${(g.cellWidth / density).roundToInt()}", Offset(g.cellWidth / 2, y - 12.dp.toPx()), p)
            label(measurer, "× ${g.columns}", Offset(g.width - 14.dp.toPx(), y - 12.dp.toPx()), p)
        }
    }

    // 3 · Row lines, drawn left to right, dashed.
    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
    for (r in 0 until g.rows) {
        val p = phase(time, RowsStart + r * 50f, 500f)
        if (p <= 0f) continue
        val top = r * pitchY
        drawLine(spec.copy(alpha = 0.55f), Offset(0f, top), Offset(g.width * p, top), line, pathEffect = dash)
        drawLine(spec.copy(alpha = 0.55f), Offset(0f, top + g.rowHeight), Offset(g.width * p, top + g.rowHeight), line, pathEffect = dash)
    }

    // 4 · The gutter, once across and once down: the same number both ways.
    phase(time, GuttersStart).let { p ->
        if (p > 0f && g.columns > 1 && g.rows > 1) {
            val across = Offset(g.cellWidth, g.rowHeight * 0.5f)
            dimension(across, across + Offset(g.gap, 0f), p)
            val down = Offset((g.columns - 1) * pitchX + g.cellWidth / 2, g.rowHeight)
            dimension(down, down + Offset(0f, g.gap), p)
            val text = "GAP ${(g.gap / density).roundToInt()}"
            label(measurer, text, across + Offset(g.gap / 2, -14.dp.toPx()), p, filled = true)
        }
    }

    // 5 · Every tile's outline and span, rippling out from the wave's origin.
    val from = when (origin) {
        BentoOrigin.TopStart -> Offset.Zero
        BentoOrigin.Center -> Offset(g.width / 2, g.height / 2)
        is BentoOrigin.Point -> origin.offset
    }
    g.tiles.forEach { tile ->
        val b = tile.bounds
        val cells = (b.center - from).getDistance() / pitchX
        val p = phase(time, SpansStart + cells * StepPerCell, 360f)
        if (p <= 0f) return@forEach
        drawRoundRect(
            spec.copy(alpha = p),
            topLeft = b.topLeft,
            size = b.size,
            cornerRadius = CornerRadius(radius),
            style = Stroke(1.5.dp.toPx()),
        )
        scale(0.6f + 0.4f * p, pivot = b.center) {
            label(measurer, tile.cell.span.toString(), b.center, p, filled = true)
        }
    }

    // 6 · The corner radius, on the first tile.
    g.tiles.firstOrNull()?.bounds?.let { b ->
        val p = phase(time, SpansStart + 300f)
        if (p > 0f && radius > 1f) radiusMark(b, radius, p, measurer)
    }
}

private fun DrawScope.radiusMark(b: Rect, radius: Float, p: Float, measurer: TextMeasurer) {
    val r = radius.coerceAtMost(b.minDimension / 2)
    drawArc(BentoColors.Spec, 180f, 90f * p, false, b.topLeft, Size(r * 2, r * 2), style = Stroke(2.5.dp.toPx()))
    val corner = b.topLeft + Offset(r, r)
    drawCircle(BentoColors.Spec, 2.5.dp.toPx() * p, corner)
    label(measurer, "R ${(r / density).roundToInt()}", corner + Offset(22.dp.toPx(), 2.dp.toPx()), p)
}

/** A measured span with end ticks, drawn outward from its start. */
private fun DrawScope.dimension(from: Offset, to: Offset, progress: Float) {
    val end = from + (to - from) * progress
    val stroke = 1.dp.toPx()
    drawLine(BentoColors.Spec, from, end, stroke)
    val horizontal = kotlin.math.abs(to.y - from.y) < kotlin.math.abs(to.x - from.x)
    val tick = if (horizontal) Offset(0f, 4.dp.toPx()) else Offset(4.dp.toPx(), 0f)
    drawLine(BentoColors.Spec, from - tick, from + tick, stroke)
    if (progress >= 0.99f) drawLine(BentoColors.Spec, to - tick, to + tick, stroke)
}

/** A label centred on [at]: blue on the page, or white on a blue pill when [filled]. */
private fun DrawScope.label(measurer: TextMeasurer, text: String, at: Offset, progress: Float, filled: Boolean = false) {
    val alpha = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
    if (alpha <= 0f) return
    val layout = measurer.measure(text, BentoType.Caption.copy(color = if (filled) Color.White else BentoColors.Spec))
    val w = layout.size.width.toFloat()
    val h = layout.size.height.toFloat()
    val padX = 7.dp.toPx()
    val padY = 3.dp.toPx()
    val topLeft = Offset(at.x - w / 2, at.y - h / 2)
    if (filled) {
        drawRoundRect(
            BentoColors.Spec.copy(alpha = alpha),
            topLeft - Offset(padX, padY),
            Size(w + padX * 2, h + padY * 2),
            CornerRadius((h + padY * 2) / 2),
        )
    }
    drawText(layout, topLeft = topLeft, alpha = alpha)
}
