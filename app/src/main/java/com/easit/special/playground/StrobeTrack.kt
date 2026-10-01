package com.easit.special.playground

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Past positions of a moving object, taken at even steps of *motion* time, like a
 * strobe photograph. Bunched ghosts mean slow, spread ghosts mean fast, and the
 * spacing looks the same at every playback speed.
 */
class Strobe(private val capacity: Int = 40, private val stepMillis: Long = 18) {
    val ghosts = mutableStateListOf<Float>()
    private var lastNanos = Long.MIN_VALUE

    fun clear() {
        ghosts.clear()
        lastNanos = Long.MIN_VALUE
    }

    /** Call every frame; [scale] is the current [com.easit.special.core.motion.LocalMotionScale]. */
    fun record(value: Float, nowNanos: Long, scale: Float) {
        if (lastNanos != Long.MIN_VALUE && nowNanos - lastNanos < stepMillis * 1_000_000 * scale) return
        lastNanos = nowNanos
        ghosts.add(value)
        if (ghosts.size > capacity) ghosts.removeAt(0)
    }
}

/** Where 0 and 1 sit across the track's width. Leaves room for big overshoot on both sides. */
private const val TrackStart = 0.3f
private const val TrackEnd = 0.7f

/**
 * A rail with a puck travelling from 0 (left mark) to 1 (right mark), its strobe
 * trail behind it. With [compare], a second rail below runs the pinned motion.
 */
@Composable
fun StrobeTrack(
    value: () -> Float,
    ghosts: List<Float>,
    modifier: Modifier = Modifier,
    compare: (() -> Float)? = null,
) {
    Canvas(modifier) {
        val main = if (compare == null) size.height / 2 else size.height * 0.36f
        rail(main)
        val radius = 11.dp.toPx()
        ghosts.forEachIndexed { i, ghost ->
            val age = (i + 1f) / ghosts.size
            drawCircle(LabColors.Accent.copy(alpha = 0.04f + 0.22f * age), radius, Offset(trackX(ghost), main))
        }
        if (compare != null) {
            val other = size.height * 0.72f
            rail(other)
            drawCircle(LabColors.Compare, radius * 0.8f, Offset(trackX(compare()), other), style = Stroke(2.dp.toPx()))
        }
        drawCircle(LabColors.Accent, radius, Offset(trackX(value()), main))
    }
}

private fun DrawScope.trackX(value: Float) = size.width * (TrackStart + (TrackEnd - TrackStart) * value)

/** A hairline rail with tick marks at 0 and 1. */
private fun DrawScope.rail(y: Float) {
    val line = 1.dp.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))
    drawLine(LabColors.Hairline, Offset(0f, y), Offset(size.width, y), line, pathEffect = dash)
    drawLine(LabColors.HairlineStrong, Offset(trackX(0f), y), Offset(trackX(1f), y), line)
    val tick = 14.dp.toPx()
    listOf(0f, 1f).forEach { mark ->
        drawLine(LabColors.ContentTertiary, Offset(trackX(mark), y - tick), Offset(trackX(mark), y + tick), line)
    }
}
