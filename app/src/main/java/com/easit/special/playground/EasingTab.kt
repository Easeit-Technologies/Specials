package com.easit.special.playground

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.motionTween
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

/** The editor's vertical range. Wide enough for every style's bouncy approximation (Brutal · pop reaches 2). */
private const val YMin = -0.5f
private const val YMax = 2f

/**
 * Easing tab: a cubic-bézier editor with two draggable handles, a puck that runs
 * the curve on tap with its strobe trail, a duration slider and presets.
 */
@Composable
fun EasingTab(
    bezier: CubicBezier,
    onBezier: (CubicBezier) -> Unit,
    durationMillis: Int,
    onDuration: (Int) -> Unit,
    speed: Float,
    onSpeed: (Float) -> Unit,
) {
    val scope = rememberCoroutineScope()
    // Linear time, 0..1, of the run in progress. The puck and the editor's dot both read it.
    val clock = remember { Animatable(1f) }
    var forward by remember { mutableStateOf(false) }
    val strobe = remember { Strobe() }
    var playKey by remember { mutableIntStateOf(0) }

    fun position(time: Float): Float = bezier.valueAt(time).let { if (forward) it else 1f - it }

    Column {
        LabPanel(padding = PaddingValues(0.dp)) {
            CompositionLocalProvider(LocalMotionScale provides 1f / speed) {
                val scale = LocalMotionScale.current
                val run = motionTween<Float>(durationMillis, easing = LinearEasing)
                val play: () -> Unit = {
                    forward = !forward
                    strobe.clear()
                    scope.launch {
                        clock.snapTo(0f)
                        clock.animateTo(1f, run) { strobe.record(position(value), System.nanoTime(), scale) }
                    }
                }
                LaunchedEffect(playKey) { if (playKey > 0) play() }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clickable(onClickLabel = "Play the curve", role = Role.Button, onClick = play),
                ) {
                    StrobeTrack(value = { position(clock.value) }, ghosts = strobe.ghosts, modifier = Modifier.fillMaxSize())
                    Text("TAP TO PLAY", style = LabType.Caption, modifier = Modifier.padding(LabSpacing.M))
                }
            }
        }
        SpeedRow(speed, onSpeed, Modifier.padding(top = LabSpacing.Xs))
        Spacer(Modifier.height(LabSpacing.M))

        LabPanel {
            LabSectionTitle("Curve", value = "$durationMillis ms")
            Spacer(Modifier.height(LabSpacing.S))
            BezierEditor(
                bezier = bezier,
                onBezier = onBezier,
                progress = { if (clock.isRunning) clock.value else null },
                onRelease = { playKey++ },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f),
            )
            Spacer(Modifier.height(LabSpacing.S))
            Text(
                "cubic-bezier(${bezier.arguments()})",
                style = LabType.Mono.copy(color = LabColors.Accent),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(LabSpacing.Xs))
            Text(
                "Drag the handles. x is time, so it stays between 0 and 1; y can overshoot.",
                style = LabType.Body,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(LabSpacing.M))

        LabPanel {
            LabSlider(
                label = "Duration",
                value = "$durationMillis ms",
                position = durationMillis.toFloat(),
                range = 50f..1500f,
                onPosition = { onDuration((it / 10).roundToInt() * 10) },
                onFinished = { playKey++ },
            )
        }
        Spacer(Modifier.height(LabSpacing.M))

        LabPanel {
            LabSectionTitle("Presets")
            Spacer(Modifier.height(LabSpacing.Xs))
            PresetRows(
                presets = EasingPresets,
                group = { it.group },
                name = { it.name },
                isSelected = { it.bezier == bezier && it.durationMillis == durationMillis },
                onSelect = {
                    onBezier(it.bezier)
                    onDuration(it.durationMillis)
                    playKey++
                },
            )
            Spacer(Modifier.height(LabSpacing.S))
            Text(
                "Style presets are each spring's tween approximation from its bundle's motion.json.",
                style = LabType.Body,
            )
        }
    }
}

/** Maps curve space (x 0..1, y [YMin]..[YMax]) onto the editor, leaving room around it for the handles. */
private class EditorArea(size: Size, pad: Float) {
    private val left = pad
    private val bottom = size.height - pad
    val width = size.width - pad * 2
    val height = size.height - pad * 2

    fun toPx(x: Float, y: Float) = Offset(left + x * width, bottom - (y - YMin) / (YMax - YMin) * height)
}

/**
 * The curve with its two control handles. A touch picks the nearer handle within a
 * generous reach (44 dp, so an 88 dp target), then drags it; touches elsewhere fall
 * through to the page's scroll. Values snap to 0.01 so exports stay clean.
 */
@Composable
private fun BezierEditor(
    bezier: CubicBezier,
    onBezier: (CubicBezier) -> Unit,
    progress: () -> Float?,
    onRelease: () -> Unit,
    modifier: Modifier,
) {
    val current by rememberUpdatedState(bezier)
    val update by rememberUpdatedState(onBezier)
    val release by rememberUpdatedState(onRelease)
    var active by remember { mutableIntStateOf(0) }

    Canvas(
        modifier
            .semantics { contentDescription = "Curve editor: drag the two handles to shape the easing" }
            .pointerInput(Unit) {
                val reach = 44.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val area = EditorArea(Size(size.width.toFloat(), size.height.toFloat()), HandlePad.toPx())
                    val start = current
                    val d1 = (down.position - area.toPx(start.x1, start.y1)).getDistance()
                    val d2 = (down.position - area.toPx(start.x2, start.y2)).getDistance()
                    if (min(d1, d2) > reach) return@awaitEachGesture
                    val handle = if (d1 <= d2) 1 else 2
                    down.consume()
                    active = handle
                    // Track the unrounded position so slow drags still move between 0.01 steps.
                    var x = if (handle == 1) start.x1 else start.x2
                    var y = if (handle == 1) start.y1 else start.y2
                    try {
                        drag(down.id) { change ->
                            val delta = change.positionChange()
                            x = (x + delta.x / area.width).coerceIn(0f, 1f)
                            y = (y - delta.y / area.height * (YMax - YMin)).coerceIn(YMin, YMax)
                            val snappedX = (x * 100).roundToInt() / 100f
                            val snappedY = (y * 100).roundToInt() / 100f
                            val now = current
                            update(if (handle == 1) now.copy(x1 = snappedX, y1 = snappedY) else now.copy(x2 = snappedX, y2 = snappedY))
                            change.consume()
                        }
                    } finally {
                        active = 0
                    }
                    release()
                }
            },
    ) {
        val area = EditorArea(size, HandlePad.toPx())
        val line = 1.dp.toPx()
        val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))

        // Quarter grid inside the unit square, its frame, and the 0 / 1 levels across the overshoot room.
        for (i in 1..3) {
            val f = i / 4f
            drawLine(LabColors.Grid, area.toPx(f, 0f), area.toPx(f, 1f), line)
            drawLine(LabColors.Grid, area.toPx(0f, f), area.toPx(1f, f), line)
        }
        drawLine(LabColors.HairlineStrong, area.toPx(0f, 0f), area.toPx(0f, 1f), line)
        drawLine(LabColors.HairlineStrong, area.toPx(1f, 0f), area.toPx(1f, 1f), line)
        listOf(0f, 1f).forEach { level ->
            val a = area.toPx(0f, level)
            val b = area.toPx(1f, level)
            drawLine(LabColors.Hairline, Offset(0f, a.y), Offset(size.width, a.y), line, pathEffect = dash)
            drawLine(LabColors.HairlineStrong, a, b, line)
        }
        drawLine(LabColors.Grid, area.toPx(0f, 0f), area.toPx(1f, 1f), line, pathEffect = dash)

        val p0 = area.toPx(0f, 0f)
        val p1 = area.toPx(bezier.x1, bezier.y1)
        val p2 = area.toPx(bezier.x2, bezier.y2)
        val p3 = area.toPx(1f, 1f)
        drawLine(LabColors.ContentTertiary, p0, p1, 1.5.dp.toPx())
        drawLine(LabColors.ContentTertiary, p3, p2, 1.5.dp.toPx())
        val path = Path().apply {
            moveTo(p0.x, p0.y)
            cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
        }
        drawPath(path, LabColors.Accent, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(LabColors.ContentSecondary, 3.dp.toPx(), p0)
        drawCircle(LabColors.ContentSecondary, 3.dp.toPx(), p3)

        progress()?.let { t ->
            val point = area.toPx(t, bezier.valueAt(t))
            drawLine(LabColors.Accent.copy(alpha = 0.35f), Offset(point.x, 0f), Offset(point.x, size.height), line)
            drawCircle(LabColors.Accent.copy(alpha = 0.25f), 9.dp.toPx(), point)
            drawCircle(LabColors.Accent, 4.5.dp.toPx(), point)
        }

        listOf(1 to p1, 2 to p2).forEach { (id, p) ->
            val radius = if (active == id) 13.dp.toPx() else 10.dp.toPx()
            if (active == id) drawCircle(LabColors.AccentQuiet, radius * 2.2f, p)
            drawCircle(LabColors.Base, radius, p)
            drawCircle(LabColors.Accent, radius, p, style = Stroke(2.dp.toPx()))
            drawCircle(LabColors.ContentPrimary, 3.dp.toPx(), p)
        }
    }
}

/** Room around the unit square so handles at its edges are fully visible and grabbable. */
private val HandlePad = 22.dp
