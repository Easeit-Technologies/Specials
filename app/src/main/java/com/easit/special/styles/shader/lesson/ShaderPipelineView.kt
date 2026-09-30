package com.easit.special.styles.shader.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.motionSpring
import com.easit.special.styles.shader.LocalShaderStyle
import com.easit.special.styles.shader.ShaderAurora
import com.easit.special.styles.shader.ShaderColors
import com.easit.special.styles.shader.ShaderGlowText
import com.easit.special.styles.shader.ShaderMotion
import com.easit.special.styles.shader.ShaderPanel
import com.easit.special.styles.shader.ShaderShapes
import com.easit.special.styles.shader.ShaderSpacing
import com.easit.special.styles.shader.ShaderStyle
import com.easit.special.styles.shader.ShaderType
import com.easit.special.styles.shader.agslAvailable
import com.easit.special.styles.shader.drawVeil
import com.easit.special.styles.shader.filmGrain
import com.easit.special.styles.shader.runsAgsl
import com.easit.special.styles.shader.shimmerBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** One step of the pipeline: what it's called, which uniforms drive it, and what it draws. */
class PipelineStage(
    val name: String,
    val detail: (ShaderStyle) -> String,
    val cost: String,
    val preview: @Composable (ShaderStyle) -> Unit,
)

/** The AGSL pipeline: one program, stopped early by its `stage` uniform, then two overlays. */
val AgslPipeline = listOf(
    PipelineStage("Noise field", { "scale ${"%.1f".format(it.scale)} · flow ${"%.2f".format(it.flow)}/s" }, "fbm · 4 octaves") {
        ShaderAurora(Modifier.fillMaxSize(), stage = 0)
    },
    PipelineStage("Domain warp", { "warp ${"%.1f".format(it.warp)}" }, "+2 fbm") {
        ShaderAurora(Modifier.fillMaxSize(), stage = 1)
    },
    PipelineStage("Gradient map", { "4 hues · ${hue(it)} · ${(it.intensity * 100).roundToInt()}%" }, "mix · exp") {
        ShaderAurora(Modifier.fillMaxSize(), stage = 2)
    },
    PipelineStage("Film grain", { "${(it.grain * 100).roundToInt()}% · shown ×3" }, "1 hash") { style ->
        Box(Modifier.fillMaxSize().filmGrain(style.grain * 3f)) { ShaderAurora(Modifier.fillMaxSize()) }
    },
    PipelineStage("Composite", { "veil ${(it.veil * 100).roundToInt()}% · field at ${(it.renderScale * 100).roundToInt()}% res" }, "overlays") { style ->
        Composite(style)
    },
)

/** The API 31–32 pipeline: gradients and a bitmap standing in for each AGSL stage. */
val FallbackPipeline = listOf(
    PipelineStage("Four blobs", { "radial gradients · scale ${"%.1f".format(it.scale)}" }, "no AGSL") {
        ShaderAurora(Modifier.fillMaxSize(), stage = 0)
    },
    PipelineStage("Screen blend", { "orbits × warp ${"%.1f".format(it.warp)} · ${hue(it)}" }, "BlendMode.Screen") {
        ShaderAurora(Modifier.fillMaxSize(), stage = 1)
    },
    PipelineStage("Tiled grain", { "${(it.grain * 100).roundToInt()}% · shown ×3" }, "128 px bitmap") { style ->
        Box(Modifier.fillMaxSize().filmGrain(style.grain * 3f)) { ShaderAurora(Modifier.fillMaxSize()) }
    },
    PipelineStage("Composite", { "veil ${(it.veil * 100).roundToInt()}%" }, "overlays") { style ->
        Composite(style)
    },
)

private fun hue(style: ShaderStyle) = "hue ${if (style.hueShift >= 0) "+" else "−"}${kotlin.math.abs(style.hueShift).roundToInt()}°"

/** The finished thing, small: field, veil, grain and a line of lit text. */
@Composable
private fun Composite(style: ShaderStyle) {
    Box(Modifier.fillMaxSize().filmGrain(style.grain)) {
        ShaderAurora(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().drawBehind { drawVeil(style.veil) })
        ShaderGlowText(
            "Aa",
            style = ShaderType.Title.copy(fontSize = 20.sp, lineHeight = 22.sp),
            modifier = Modifier.padding(start = 10.dp, top = 6.dp),
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .size(42.dp, 16.dp)
                .clip(ShaderShapes.Pill)
                .drawBehind { drawRect(ShaderColors.Deep) }
                .shimmerBorder(ShaderShapes.Pill, width = 1.dp),
        )
    }
}

/**
 * The shader taken apart: each stage of the pipeline in its own live panel, labelled
 * with the uniforms that drive it. The stages develop one after another, left to
 * right, like a print coming up in a tray. Tap to run it again.
 */
@Composable
fun ShaderPipelineView(modifier: Modifier = Modifier) {
    val style = LocalShaderStyle.current
    val stages = if (style.runsAgsl()) AgslPipeline else FallbackPipeline
    var run by remember { mutableIntStateOf(0) }
    val reveals = remember(run, stages) { List(stages.size) { Animatable(0f) } }
    val spec = motionSpring<Float>(ShaderMotion.EmergeDamping, ShaderMotion.EmergeStiffness)
    val scale = LocalMotionScale.current
    LaunchedEffect(reveals) {
        reveals.forEachIndexed { i, reveal ->
            launch {
                delay(((180 + i * 240) * scale).toLong())
                reveal.animateTo(1f, spec)
            }
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .clickable(remember { MutableInteractionSource() }, null) { run++ }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ShaderSpacing.Gutter, vertical = ShaderSpacing.L),
        verticalArrangement = Arrangement.Center,
    ) {
        if (!style.runsAgsl()) {
            FallbackNote()
            Spacer(Modifier.height(ShaderSpacing.L))
        }
        stages.forEachIndexed { i, stage ->
            StageRow(i, stage, style, reveal = { reveals[i].value })
            if (i < stages.lastIndex) Connector(reveal = { reveals[i + 1].value })
        }
        Spacer(Modifier.height(ShaderSpacing.L))
        Text(
            "TAP TO RUN THE PIPELINE AGAIN",
            style = ShaderType.Caption,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private val PreviewWidth = 124.dp
private val PreviewHeight = 64.dp

@Composable
private fun StageRow(index: Int, stage: PipelineStage, style: ShaderStyle, reveal: () -> Float) {
    Row(
        Modifier.graphicsLayer {
            val p = reveal()
            alpha = (p * 2f).coerceIn(0f, 1f)
            translationX = (1f - p) * 12.dp.toPx()
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(PreviewWidth, PreviewHeight)
                .clip(ShaderShapes.Inner)
                .drawWithContent {
                    drawRect(ShaderColors.Void)
                    // Develops left to right.
                    clipRect(right = size.width * reveal().coerceIn(0f, 1f)) { this@drawWithContent.drawContent() }
                    drawRoundRectEdge()
                },
        ) {
            stage.preview(style)
        }
        Spacer(Modifier.width(ShaderSpacing.L))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${index + 1}", style = ShaderType.Mono.copy(color = style.palette[0]), modifier = Modifier.width(20.dp))
                Text(stage.name, style = ShaderType.Label)
            }
            Spacer(Modifier.height(2.dp))
            Text(stage.detail(style), style = ShaderType.Body.copy(fontSize = 12.sp, lineHeight = 16.sp), modifier = Modifier.padding(start = 20.dp))
            Text(stage.cost.uppercase(), style = ShaderType.Caption.copy(fontSize = 9.sp), modifier = Modifier.padding(start = 20.dp, top = 2.dp))
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoundRectEdge() {
    drawRoundRect(
        Color.White.copy(alpha = 0.14f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()),
    )
}

/** The wire between two stages; the next stage's colour runs down it as it develops. */
@Composable
private fun Connector(reveal: () -> Float) {
    val palette = LocalShaderStyle.current.palette
    Box(
        Modifier
            .width(PreviewWidth)
            .height(14.dp)
            .drawBehind {
                val x = size.width / 2
                drawLine(Color.White.copy(alpha = 0.12f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                val p = reveal().coerceIn(0f, 1f)
                if (p > 0f) drawLine(palette[0].copy(alpha = 0.8f), Offset(x, 0f), Offset(x, size.height * p), 1.5.dp.toPx())
            },
    )
}

@Composable
private fun FallbackNote() {
    val text = if (agslAvailable()) {
        "Showing the Android 12 fallback. Switch back to AGSL in the panel to compare."
    } else {
        "AGSL needs Android 13 (API 33). This device runs the fallback: gradients for the field, a noise bitmap for grain, rings of light for ripples. Same palette, same motion, less detail."
    }
    ShaderPanel(Modifier.fillMaxWidth(), shape = ShaderShapes.Inner) {
        Text(text, style = ShaderType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp), modifier = Modifier.padding(ShaderSpacing.M))
    }
}
