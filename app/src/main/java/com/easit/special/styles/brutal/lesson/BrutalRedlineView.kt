package com.easit.special.styles.brutal.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.styles.brutal.BrutalCard
import com.easit.special.styles.brutal.BrutalColors
import com.easit.special.styles.brutal.BrutalSpacing
import com.easit.special.styles.brutal.BrutalStyle
import com.easit.special.styles.brutal.BrutalType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val CardWidth = 220.dp
private val CardHeight = 150.dp

/**
 * A block with its spec drawn on top, the way a designer hands it to a developer:
 * red dimension lines draw themselves in, one measurement at a time, with the live
 * values from the current recipe. Tap to measure again.
 */
@Composable
fun BrutalRedlineView(style: BrutalStyle, modifier: Modifier = Modifier) {
    var run by remember { mutableIntStateOf(0) }
    val marks = remember(run) { List(5) { Animatable(0f) } }
    val scale = LocalMotionScale.current
    LaunchedEffect(marks) {
        marks.forEachIndexed { i, mark ->
            launch {
                delay(((250 + i * 280) * scale).toLong())
                mark.animateTo(1f, tween((650 * scale).roundToInt(), easing = FastOutSlowInEasing))
            }
        }
    }
    val measurer = rememberTextMeasurer()

    Box(modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null) { run++ }) {
        BrutalCard(Modifier.align(Alignment.Center).size(CardWidth, CardHeight), fill = BrutalColors.Yellow) {
            Text("STREAK", style = BrutalType.Mono)
            Text("12", style = BrutalType.Numeric)
        }
        Canvas(Modifier.fillMaxSize()) {
            val cw = CardWidth.toPx()
            val ch = CardHeight.toPx()
            val left = (size.width - cw) / 2
            val top = (size.height - ch) / 2
            val right = left + cw
            val bottom = top + ch
            val b = style.border.toPx()
            val s = style.shadow.toPx()
            val r = style.radius.toPx()
            val pad = BrutalSpacing.CardPadding.toPx()
            val gap = 12.dp.toPx()

            // 1 · Corner radius
            marks[0].value.let { p ->
                if (r > 1f) {
                    drawArc(BrutalColors.Redline, 180f, 90f * p, false, Offset(left, top), Size(r * 2, r * 2), style = Stroke(2.dp.toPx()))
                }
                val from = Offset(left + r * 0.29f, top + r * 0.29f)
                val to = Offset(left - 8.dp.toPx(), top - 30.dp.toPx())
                leader(from, to, p)
                label(measurer, "RADIUS ${style.radius.value.roundToInt()}", to, alignEnd = true, p)
            }
            // 2 · Border
            marks[1].value.let { p ->
                val x = left + cw * 0.62f
                val to = Offset(x, top - 30.dp.toPx())
                leader(Offset(x, top + b / 2), to, p)
                label(measurer, "BORDER ${"%.1f".format(style.border.value).removeSuffix(".0")}", to, alignEnd = false, p)
            }
            // 3 · Shadow offset (and blur, which should read 0)
            marks[2].value.let { p ->
                if (s > 1f) {
                    dimension(Offset(right, bottom + s + gap), Offset(right + s, bottom + s + gap), p)
                    dimension(Offset(right + s + gap, bottom), Offset(right + s + gap, bottom + s), p)
                }
                val blur = style.shadowBlur.value.roundToInt()
                label(
                    measurer,
                    "SHADOW ${style.shadow.value.roundToInt()} · BLUR $blur",
                    Offset(right + s, bottom + s + gap + 18.dp.toPx()),
                    alignEnd = true,
                    p,
                )
            }
            // 4 · Padding
            marks[3].value.let { p ->
                val x = right - 30.dp.toPx()
                dimension(Offset(x, top + b), Offset(x, top + pad), p)
                val to = Offset(right + 16.dp.toPx(), top + pad / 2)
                leader(Offset(x, top + pad / 2), to, p)
                label(measurer, "PAD ${BrutalSpacing.CardPadding.value.roundToInt()}", to, alignEnd = false, p)
            }
            // 5 · Type
            marks[4].value.let { p ->
                val y = top + pad + 16.dp.toPx() + 30.dp.toPx()
                val to = Offset(right + 16.dp.toPx(), y)
                leader(Offset(left + pad + 72.dp.toPx(), y), to, p)
                label(measurer, "56 · BLACK", to, alignEnd = false, p)
            }
        }
        Text(
            "TAP TO MEASURE AGAIN",
            style = BrutalType.Mono.copy(color = BrutalColors.Redline),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
        )
    }
}

private fun DrawScope.leader(from: Offset, to: Offset, progress: Float) {
    if (progress <= 0f) return
    drawCircle(BrutalColors.Redline, 3.dp.toPx(), from)
    drawLine(BrutalColors.Redline, from, from + (to - from) * progress, 1.5.dp.toPx())
}

/** A measured span with end ticks, drawn outward from its start. */
private fun DrawScope.dimension(from: Offset, to: Offset, progress: Float) {
    if (progress <= 0f) return
    val end = from + (to - from) * progress
    drawLine(BrutalColors.Redline, from, end, 1.5.dp.toPx())
    val horizontal = kotlin.math.abs(to.y - from.y) < kotlin.math.abs(to.x - from.x)
    val tick = if (horizontal) Offset(0f, 5.dp.toPx()) else Offset(5.dp.toPx(), 0f)
    drawLine(BrutalColors.Redline, from - tick, from + tick, 1.5.dp.toPx())
    if (progress >= 0.99f) drawLine(BrutalColors.Redline, to - tick, to + tick, 1.5.dp.toPx())
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, at: Offset, alignEnd: Boolean, progress: Float) {
    val alpha = ((progress - 0.6f) / 0.4f).coerceIn(0f, 1f)
    if (alpha <= 0f) return
    val layout = measurer.measure(text, BrutalType.Mono.copy(color = BrutalColors.Redline))
    val w = layout.size.width.toFloat()
    val h = layout.size.height.toFloat()
    val inset = 4.dp.toPx()
    val x = if (alignEnd) at.x - w - inset else at.x + inset
    val topLeft = Offset(x, at.y - h / 2)
    drawRect(BrutalColors.Paper.copy(alpha = alpha), topLeft - Offset(inset, 2.dp.toPx()), Size(w + inset * 2, h + 4.dp.toPx()))
    drawText(layout, topLeft = topLeft, alpha = alpha)
}
