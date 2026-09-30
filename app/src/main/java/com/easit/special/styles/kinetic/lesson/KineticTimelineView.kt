package com.easit.special.styles.kinetic.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.styles.kinetic.KineticColors
import com.easit.special.styles.kinetic.KineticLetters
import com.easit.special.styles.kinetic.KineticMotion
import com.easit.special.styles.kinetic.KineticSpacing
import com.easit.special.styles.kinetic.KineticStyle
import com.easit.special.styles.kinetic.KineticType
import com.easit.special.styles.kinetic.LetterStagger
import com.easit.special.styles.kinetic.rememberChoreographyClock
import com.easit.special.styles.kinetic.rememberLetterCurve
import kotlin.math.min
import kotlin.math.roundToInt

private const val Word = "KINETIC"
private const val LeadInMillis = 240f
private const val TailMillis = 320f

/**
 * One word taken apart in time. Every letter is a lane on a timeline: a dotted wait
 * for its delay, then a bar as long as its spring, with the spring's own curve drawn
 * inside. A playhead sweeps across while the word above assembles on the same clock,
 * so what you see and what's plotted can't drift. Tap to run it again.
 */
@Composable
fun KineticTimelineView(style: KineticStyle, modifier: Modifier = Modifier) {
    var run by remember { mutableIntStateOf(0) }
    val curve = rememberLetterCurve(style.damping, KineticMotion.RiseStiffness)
    val stagger = remember(curve, style.letterStaggerMillis) {
        LetterStagger(Word.length, LeadInMillis, style.letterStaggerMillis, curve)
    }
    val total = stagger.endMillis + TailMillis
    val clock = rememberChoreographyClock(run, total)
    val measurer = rememberTextMeasurer()

    Column(
        modifier
            .fillMaxSize()
            .clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Replay") { run++ }
            .padding(horizontal = KineticSpacing.Gutter),
    ) {
        Spacer(Modifier.height(KineticSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText("TIMELINE · ${Word.length} LETTERS", style = KineticType.Meta, modifier = Modifier.weight(1f))
            TimeReadout { min(clock.millis, total) }
        }
        Spacer(Modifier.height(KineticSpacing.M))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val size = min(KineticType.Display.fontSize.value, maxWidth.value / 4.3f)
            val ratio = size / KineticType.Display.fontSize.value
            KineticLetters(
                AnnotatedString(Word),
                stagger = stagger,
                now = { clock.millis },
                style = KineticType.Display.copy(
                    fontSize = size.sp,
                    lineHeight = (KineticType.Display.lineHeight.value * ratio).sp,
                    letterSpacing = (style.tracking * ratio).sp,
                ),
            )
        }
        Spacer(Modifier.height(KineticSpacing.Xl))
        Canvas(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .semantics { contentDescription = "Timeline: ${Word.length} letters, ${style.letterStaggerMillis.roundToInt()} ms apart" },
        ) {
            drawTimeline(measurer, stagger, total, clock.millis)
        }
        BasicText(
            "TAP TO REPLAY · EACH BAR IS ONE LETTER",
            style = KineticType.Meta,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = KineticSpacing.M),
        )
    }
}

/** The only part of the view that recomposes every frame. */
@Composable
private fun TimeReadout(now: () -> Float) {
    BasicText("T = ${now().roundToInt().toString().padStart(4, ' ')} MS", style = KineticType.Meta.copy(color = KineticColors.Accent))
}

private fun DrawScope.drawTimeline(measurer: TextMeasurer, stagger: LetterStagger, total: Float, clockMillis: Float) {
    val now = min(clockMillis, total)
    val label = 28.dp.toPx()
    val axis = 22.dp.toPx()
    val lane = min((size.height - axis) / stagger.letters, 34.dp.toPx())
    val width = size.width - label
    val hair = KineticSpacing.Hairline.toPx()
    fun x(ms: Float) = label + (ms / total).coerceIn(0f, 1f) * width
    val lanesBottom = lane * stagger.letters
    val dotted = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx()))

    for (i in 0 until stagger.letters) {
        val top = lane * i
        val cy = top + lane / 2
        val start = stagger.startOf(i)
        val end = start + stagger.curve.durationMillis
        val p = stagger.progress(i, clockMillis)
        val moving = p > 0f && clockMillis < end

        // The letter's name, lit while it moves.
        val color = when {
            moving -> KineticColors.Accent
            p > 0f -> KineticColors.Paper
            else -> KineticColors.Muted
        }
        val letter = measurer.measure(Word[i].toString(), KineticType.Meta.copy(color = color))
        drawText(letter, topLeft = Offset(0f, cy - letter.size.height / 2f))

        // The wait: its delay, dotted.
        if (start > 0f) drawLine(KineticColors.Edge, Offset(x(0f), cy), Offset(x(start), cy), hair, pathEffect = dotted)

        // The motion: a bar as long as the spring, with the spring drawn inside it.
        val barTop = top + lane * 0.18f
        val barHeight = lane * 0.64f
        drawRect(KineticColors.Line, Offset(x(start), barTop), Size(x(end) - x(start), barHeight))
        if (now > start) {
            drawRect(KineticColors.Accent.copy(alpha = 0.16f), Offset(x(start), barTop), Size(x(min(now, end)) - x(start), barHeight))
        }
        val path = Path()
        val samples = 28
        for (s in 0..samples) {
            val t = stagger.curve.durationMillis * s / samples
            val px = x(start + t)
            val py = barTop + barHeight - stagger.curve.at(t) * barHeight * 0.86f
            if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, KineticColors.Paper.copy(alpha = 0.55f), style = Stroke(1.25.dp.toPx(), join = StrokeJoin.Round))
        clipRect(right = x(now)) {
            drawPath(path, KineticColors.Accent, style = Stroke(1.5.dp.toPx(), join = StrokeJoin.Round))
        }
        drawRect(KineticColors.Accent, Offset(x(start) - hair, barTop), Size(hair * 2, barHeight))
    }

    // The time axis, every 100 ms.
    var tick = 0
    while (tick <= total) {
        val tx = x(tick.toFloat())
        drawLine(KineticColors.Edge, Offset(tx, lanesBottom), Offset(tx, lanesBottom + 4.dp.toPx()), hair)
        if (tick % 200 == 0) {
            val text = measurer.measure("$tick", KineticType.Meta.copy(fontSize = 10.sp, letterSpacing = 0.5.sp))
            val left = (tx - text.size.width / 2f).coerceIn(label, size.width - text.size.width)
            drawText(text, topLeft = Offset(left, lanesBottom + 6.dp.toPx()))
        }
        tick += 100
    }

    // The playhead.
    val px = x(now)
    drawLine(KineticColors.Accent, Offset(px, 0f), Offset(px, lanesBottom), 1.5.dp.toPx())
    drawRect(KineticColors.Accent, Offset(px - 3.dp.toPx(), -3.dp.toPx()), Size(6.dp.toPx(), 6.dp.toPx()))
}
