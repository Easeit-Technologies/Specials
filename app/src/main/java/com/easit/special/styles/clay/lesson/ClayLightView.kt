package com.easit.special.styles.clay.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.motionSpring
import com.easit.special.styles.clay.ClayColors
import com.easit.special.styles.clay.ClayMotion
import com.easit.special.styles.clay.ClayStyle
import com.easit.special.styles.clay.ClaySurface
import com.easit.special.styles.clay.ClayType
import com.easit.special.styles.clay.LocalClayStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val BlockWidth = 184.dp
private val BlockHeight = 128.dp

/**
 * A lump of clay under a sun you can drag. The recipe builds up one layer at a time
 * (fill, coloured shadow, highlight, shade), each labelled with its live value, and
 * every shadow and highlight swings round as the light moves. Tap the clay to build
 * it again; drag or tap anywhere else to move the sun.
 */
@Composable
fun ClayLightView(style: ClayStyle, onLightAngle: (Float) -> Unit, modifier: Modifier = Modifier) {
    var run by remember { mutableIntStateOf(0) }
    val layers = remember(run) { List(4) { Animatable(0f) } }
    val scale = LocalMotionScale.current
    val dough = motionSpring<Float>(ClayMotion.DoughDamping, ClayMotion.DoughStiffness)
    LaunchedEffect(layers) {
        layers.forEachIndexed { i, layer ->
            launch {
                delay(((200 + i * 450) * scale).toLong())
                if (i == 0) {
                    layer.animateTo(1f, dough)
                } else {
                    layer.animateTo(1f, tween((650 * scale).roundToInt(), easing = FastOutSlowInEasing))
                }
            }
        }
    }
    val aimAt by rememberUpdatedState(onLightAngle)
    val measurer = rememberTextMeasurer()
    // The block is drawn with the learner's recipe, each layer faded in by its own clock.
    val built = style.copy(
        depth = style.depth * layers[1].value,
        highlight = style.highlight * layers[2].value,
        shade = style.shade * layers[3].value,
    )

    Box(
        modifier
            .fillMaxSize()
            .semantics { contentDescription = "Light direction ${style.lightAngle.roundToInt()} degrees. Drag to move the light." }
            .pointerInput(Unit) {
                fun aim(at: Offset) {
                    val v = at - Offset(size.width / 2f, size.height / 2f)
                    if (v.getDistance() > 12.dp.toPx()) aimAt(bearing(v))
                }
                detectDragGestures(onDragStart = { aim(it) }) { change, _ ->
                    aim(change.position)
                    change.consume()
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { at ->
                    val v = at - Offset(size.width / 2f, size.height / 2f)
                    if (v.getDistance() > 12.dp.toPx()) aimAt(bearing(v))
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) { drawSunAndGuides(style) }

        CompositionLocalProvider(LocalClayStyle provides built) {
            ClaySurface(
                Modifier
                    .align(Alignment.Center)
                    .size(BlockWidth, BlockHeight)
                    .graphicsLayer {
                        // The fill arrives like the screen entrance: popped up, squashed, settled.
                        val p = layers[0].value
                        alpha = (p * 3f).coerceIn(0f, 1f)
                        scaleX = ClayMotion.EnterScaleX + (1f - ClayMotion.EnterScaleX) * p
                        scaleY = ClayMotion.EnterScaleY + (1f - ClayMotion.EnterScaleY) * p
                    }
                    .clickable(remember { MutableInteractionSource() }, null) { run++ },
                tone = ClayColors.Peach,
            ) {
                Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Bottom) {
                    Text("2 · Fill", style = ClayType.Caption)
                    Text("Peach clay", style = ClayType.Title)
                }
            }
        }

        Canvas(Modifier.fillMaxSize()) {
            drawLabels(measurer, style, layers.map { it.value })
        }
        Text(
            "Drag the sun · tap the clay",
            style = ClayType.Caption,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
        )
    }
}

/** Compass bearing of a screen-space vector: 0 is up, 90 is right. */
private fun bearing(v: Offset): Float {
    val degrees = Math.toDegrees(atan2(v.x.toDouble(), -v.y.toDouble())).toFloat()
    return (degrees + 360f) % 360f
}

private fun rotate(v: Offset, degrees: Float): Offset {
    val r = degrees * PI.toFloat() / 180f
    return Offset(v.x * cos(r) - v.y * sin(r), v.x * sin(r) + v.y * cos(r))
}

/** Distance from the block's centre to its edge along the unit vector [v]. */
private fun DrawScope.edge(v: Offset): Float {
    val hw = BlockWidth.toPx() / 2
    val hh = BlockHeight.toPx() / 2
    return min(if (abs(v.x) < 1e-3f) Float.MAX_VALUE else hw / abs(v.x), if (abs(v.y) < 1e-3f) Float.MAX_VALUE else hh / abs(v.y))
}

private fun DrawScope.orbit(): Float = (min(size.width, size.height) / 2 - 30.dp.toPx()).coerceAtMost(168.dp.toPx())

private fun DrawScope.drawSunAndGuides(style: ClayStyle) {
    val c = center
    val light = style.light
    val radius = orbit()
    val sun = c + light * radius
    val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 6.dp.toPx()))

    drawCircle(ClayColors.InkSoft.copy(alpha = 0.18f), radius, c, style = Stroke(1.5.dp.toPx(), pathEffect = dash))
    // Rays from the sun to the clay.
    listOf(-14f, 0f, 14f).forEach { spread ->
        val side = rotate(light, 90f) * spread.dp.toPx()
        drawLine(
            ClayColors.Butter.deep.copy(alpha = 0.55f),
            sun - light * 30.dp.toPx() + side,
            c + light * (edge(light) + 14.dp.toPx()) + side,
            2.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = dash,
        )
    }
    // The sun: a warm glow, eight short rays, and a lit ball.
    drawCircle(Brush.radialGradient(listOf(ClayColors.Butter.fill.copy(alpha = 0.9f), Color.Transparent), sun, 50.dp.toPx()), 50.dp.toPx(), sun)
    repeat(8) { i ->
        val ray = rotate(Offset(0f, -1f), i * 45f)
        drawLine(ClayColors.Butter.deep, sun + ray * 24.dp.toPx(), sun + ray * 31.dp.toPx(), 3.dp.toPx(), cap = StrokeCap.Round)
    }
    drawCircle(
        Brush.radialGradient(
            listOf(Color.White, ClayColors.Butter.fill, lerp(ClayColors.Butter.fill, ClayColors.Butter.deep, 0.7f)),
            center = sun + Offset(-5.dp.toPx(), -5.dp.toPx()),
            radius = 24.dp.toPx(),
        ),
        18.dp.toPx(),
        sun,
    )
}

private fun DrawScope.drawLabels(measurer: TextMeasurer, style: ClayStyle, layers: List<Float>) {
    val c = center
    val light = style.light
    val away = -light
    val depth = style.depth.toPx()
    val inner = depth * 0.5f
    val reach = 50.dp.toPx()

    // 1 · the coloured shadow, out past the far edge.
    val shadowAt = c + away * (edge(away) + depth * 0.9f)
    val shadowDir = rotate(away, -38f)
    label(measurer, "1 · Shadow, tinted", shadowAt, c + shadowDir * (edge(shadowDir) + reach + depth), layers[1])

    // 3 · the highlight, just inside the lit edge.
    val litAt = c + light * (edge(light) - inner)
    val litDir = rotate(light, 42f)
    label(measurer, "3 · Highlight ${(style.highlight * 100).roundToInt()}%", litAt, c + litDir * (edge(litDir) + reach), layers[2])

    // 4 · the shade, just inside the far edge.
    val shadeAt = c + away * (edge(away) - inner)
    val shadeDir = rotate(away, 42f)
    label(measurer, "4 · Shade ${(style.shade * 100).roundToInt()}%", shadeAt, c + shadeDir * (edge(shadeDir) + reach), layers[3])

    // The light's own label, under the sun.
    val sun = c + light * orbit()
    label(measurer, "Light ${style.lightAngle.roundToInt()}° · ${compass(style.lightAngle)}", null, sun + Offset(0f, 46.dp.toPx()), 1f)
}

/** A leader line from [anchor] (if any) to a small milk pill holding [text]. */
private fun DrawScope.label(measurer: TextMeasurer, text: String, anchor: Offset?, at: Offset, progress: Float) {
    val alpha = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
    if (alpha <= 0f) return
    val layout = measurer.measure(text, ClayType.Caption.copy(color = ClayColors.Ink))
    val padX = 10.dp.toPx()
    val padY = 5.dp.toPx()
    val w = layout.size.width + padX * 2
    val h = layout.size.height + padY * 2
    val topLeft = Offset(
        (at.x - w / 2).coerceIn(4.dp.toPx(), size.width - w - 4.dp.toPx()),
        (at.y - h / 2).coerceIn(4.dp.toPx(), size.height - h - 4.dp.toPx()),
    )
    if (anchor != null) {
        val end = topLeft + Offset(w / 2, h / 2)
        drawLine(ClayColors.Ink.copy(alpha = 0.55f * alpha), anchor, anchor + (end - anchor) * alpha, 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(ClayColors.Ink.copy(alpha = alpha), 3.5.dp.toPx(), anchor)
        drawCircle(Color.White.copy(alpha = alpha), 1.5.dp.toPx(), anchor)
    }
    drawRoundRect(
        ClayColors.Milk.deep.copy(alpha = 0.25f * alpha),
        topLeft + Offset(0f, 2.dp.toPx()),
        Size(w, h),
        CornerRadius(h / 2),
    )
    drawRoundRect(ClayColors.Milk.fill.copy(alpha = alpha), topLeft, Size(w, h), CornerRadius(h / 2))
    drawText(layout, topLeft = topLeft + Offset(padX, padY), alpha = alpha)
}
