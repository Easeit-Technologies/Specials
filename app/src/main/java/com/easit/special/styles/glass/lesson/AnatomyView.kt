package com.easit.special.styles.glass.lesson

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.motionSpring
import com.easit.special.styles.glass.GlassColors
import com.easit.special.styles.glass.GlassRadius
import com.easit.special.styles.glass.GlassShapes
import com.easit.special.styles.glass.GlassStyle
import com.easit.special.styles.glass.GlassType
import com.easit.special.styles.glass.LocalGlassBackdrop
import com.easit.special.styles.glass.glass
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** One layer of a pane, bottom to top, with what it contributes. */
class AnatomyLayer(val name: String, val detail: (GlassStyle) -> String)

val GlassAnatomy = listOf(
    AnatomyLayer("Backdrop") { "Vivid colour that moves" },
    AnatomyLayer("Blur + vibrancy") { "${it.blur.value.roundToInt()} dp · ${"%.1f".format(it.saturation)}× colour" },
    AnatomyLayer("Shade + frost") { "${(it.shade.alpha * 100).roundToInt()}% night · ${(it.tintTop.alpha * 100).roundToInt()}% → ${(it.tintBottom.alpha * 100).roundToInt()}% white" },
    AnatomyLayer("Sheen + grain") { "Light from top-left · ${(it.grain * 100).roundToInt()}% noise" },
    AnatomyLayer("Edge light") { "${it.strokeWidth.value.roundToInt()} dp inner stroke" },
    AnatomyLayer("Content") { "Full-opacity text & icons" },
)

private val Bare = GlassStyle(
    blur = 0.dp,
    saturation = 1f,
    shade = Color.Transparent,
    tintTop = Color.Transparent,
    tintBottom = Color.Transparent,
    highlight = Color.Transparent,
    strokeTop = Color.Transparent,
    strokeBottom = Color.Transparent,
    grain = 0f,
    shadowColor = Color.Transparent,
)

/**
 * A pane taken apart: its layers tilt back and separate like sheets of acetate,
 * each labelled with the live value from the current recipe. Tap to reassemble.
 */
@Composable
fun AnatomyView(style: GlassStyle, modifier: Modifier = Modifier) {
    val backdrop = LocalGlassBackdrop.current
    var exploded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(350)
        exploded = true
    }
    val progress by animateFloatAsState(
        targetValue = if (exploded) 1f else 0f,
        animationSpec = motionSpring(0.72f, 140f),
        label = "explode",
    )

    val layerStyles = listOf(
        Bare,
        Bare.copy(blur = style.blur, saturation = style.saturation),
        Bare.copy(shade = style.shade, tintTop = style.tintTop, tintBottom = style.tintBottom),
        Bare.copy(highlight = style.highlight, grain = style.grain),
        Bare.copy(strokeTop = style.strokeTop, strokeBottom = style.strokeBottom, strokeWidth = style.strokeWidth),
    )

    Box(
        modifier
            .fillMaxSize()
            .clickable(remember { MutableInteractionSource() }, null) { exploded = !exploded },
        contentAlignment = Alignment.Center,
    ) {
        GlassAnatomy.forEachIndexed { index, layer ->
            val lift = index - (GlassAnatomy.size - 1) / 2f
            val sheet = Modifier
                .size(200.dp, 128.dp)
                .graphicsLayer {
                    val p = progress
                    translationX = -70.dp.toPx() * p
                    translationY = -lift * 46.dp.toPx() * p
                    rotationX = 56f * p
                    cameraDistance = 14f * density
                }
                .drawWithContent {
                    drawContent()
                    val outline = (progress * 0.4f).coerceIn(0f, 0.4f)
                    if (outline > 0f) {
                        drawRoundRect(
                            Color.White.copy(alpha = outline),
                            cornerRadius = CornerRadius(GlassRadius.Card.toPx()),
                            style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
                        )
                    }
                }

            if (index < layerStyles.size) {
                // Layers 1–2 need the backdrop; the rest are paint on top.
                val source = if (index <= 1) backdrop else null
                Box(sheet.glass(source, GlassShapes.Card, layerStyles[index]))
            } else {
                Column(sheet.padding(20.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom) {
                    Text("NOW PLAYING", style = GlassType.Caption.copy(color = GlassColors.ContentSecondary))
                    Text("Slow Tide", style = GlassType.Title)
                    Text("Lumen Ensemble", style = GlassType.Body)
                }
            }

            Row(
                Modifier
                    .width(136.dp)
                    .graphicsLayer {
                        val p = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        alpha = p
                        translationX = 106.dp.toPx() + (1f - p) * 16.dp.toPx()
                        translationY = -lift * 46.dp.toPx() * progress
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${index + 1}", style = GlassType.Label.copy(color = GlassColors.Accent))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(layer.name, style = GlassType.Label)
                    Text(layer.detail(style), style = GlassType.Caption.copy(letterSpacing = GlassType.Label.letterSpacing))
                }
            }
        }
    }
}
