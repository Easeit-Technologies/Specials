package com.easit.special.core.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Samples of an animation from 0 to 1, plus how long it takes in real time. */
class MotionSamples(val values: FloatArray, val durationMillis: Long) {
    fun valueAt(fraction: Float): Float {
        val position = fraction.coerceIn(0f, 1f) * (values.size - 1)
        val i = position.toInt().coerceAtMost(values.size - 2)
        val t = position - i
        return values[i] + (values[i + 1] - values[i]) * t
    }
}

fun FiniteAnimationSpec<Float>.sample(count: Int = 160): MotionSamples {
    val animation = TargetBasedAnimation(this, Float.VectorConverter, 0f, 1f)
    val duration = animation.durationNanos
    val values = FloatArray(count) { i ->
        animation.getValueFromNanos(duration * i / (count - 1))
    }
    return MotionSamples(values, duration / 1_000_000)
}

/**
 * Plots how a value travels from 0 to 1 over time under [spec]. Overshoot shows
 * above the dashed target line. [playhead] (0..1 of the duration, or null) draws
 * a dot riding the curve, so learners can match what they see to its shape.
 *
 * [compare] overlays a second motion, dashed, on the same time axis: the plot then
 * spans the longer of the two, and the one that settles first rests on its target.
 */
@Composable
fun MotionCurve(
    spec: FiniteAnimationSpec<Float>,
    playhead: () -> Float?,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White,
    guideColor: Color = Color.White.copy(alpha = 0.25f),
    accent: Color = Color(0xFF7DD3FC),
    compare: FiniteAnimationSpec<Float>? = null,
    compareColor: Color = lineColor.copy(alpha = 0.45f),
) {
    val samples = remember(spec) { spec.sample() }
    val other = remember(compare) { compare?.sample() }
    val high = maxOf(1f, samples.values.max(), other?.values?.max() ?: 1f)
    val low = minOf(0f, samples.values.min(), other?.values?.min() ?: 0f)
    // Share of the time axis each curve covers; 1 unless a longer curve is overlaid.
    val span = maxOf(samples.durationMillis, other?.durationMillis ?: 0L).coerceAtLeast(1L)
    fun widthOf(s: MotionSamples) = if (other == null) 1f else s.durationMillis.toFloat() / span
    Canvas(modifier) {
        val inset = 6.dp.toPx()
        val w = size.width - inset * 2
        val h = size.height - inset * 2
        fun y(v: Float) = inset + h - (v - low) / (high - low) * h
        fun x(f: Float) = inset + f * w

        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        drawLine(guideColor, Offset(inset, y(1f)), Offset(inset + w, y(1f)), 1.dp.toPx(), pathEffect = dash)
        drawLine(guideColor, Offset(inset, y(0f)), Offset(inset + w, y(0f)), 1.dp.toPx())

        fun curve(s: MotionSamples): Path {
            val share = widthOf(s)
            val path = Path()
            s.values.forEachIndexed { i, v ->
                val px = x(i / (s.values.size - 1f) * share)
                if (i == 0) path.moveTo(px, y(v)) else path.lineTo(px, y(v))
            }
            if (share < 1f) path.lineTo(x(1f), y(s.values.last()))
            return path
        }
        other?.let {
            val dots = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
            drawPath(curve(it), compareColor, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dots))
        }
        drawPath(curve(samples), lineColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        playhead()?.let { f ->
            val point = Offset(x(f * widthOf(samples)), y(samples.valueAt(f)))
            drawLine(accent.copy(alpha = 0.4f), Offset(point.x, inset), Offset(point.x, inset + h), 1.dp.toPx())
            drawCircle(accent.copy(alpha = 0.25f), 9.dp.toPx(), point)
            drawCircle(accent, 4.5.dp.toPx(), point)
        }
    }
}
