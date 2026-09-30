package com.easit.special.styles.shader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.core.motion.rememberMotionClock
import kotlin.math.PI
import kotlin.math.sin

/**
 * The home-screen tile for this style, drawn in it: a window onto the live aurora,
 * with a small foil card drifting in it, a glowing title and a shimmer edge.
 * Self-contained, so it sits on any background.
 */
@Composable
fun ShaderTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val press = rememberPress(interaction)
    val shape = ShaderShapes.Panel
    Box(
        modifier
            .fillMaxWidth()
            .height(252.dp)
            .pressScale(press)
            .shaderGlow(shape, radius = 26.dp, strength = { 0.45f + ShaderMotion.PressGlowBoost * press.value })
            .clip(shape)
            .clickable(interaction, null, role = Role.Button, onClick = onClick)
            .filmGrain(),
    ) {
        ShaderAurora(Modifier.fillMaxSize())
        // A scrim under the text, so it reads over the brightest aurora.
        Spacer(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        Brush.verticalGradient(
                            0f to ShaderColors.Void.copy(alpha = 0.7f),
                            0.2f to ShaderColors.Void.copy(alpha = 0.5f),
                            0.42f to Color.Transparent,
                            0.62f to ShaderColors.Void.copy(alpha = 0.55f),
                            1f to ShaderColors.Void.copy(alpha = 0.86f),
                        ),
                    )
                },
        )
        FloatingFoilCard(Modifier.align(Alignment.CenterEnd).padding(end = 36.dp, bottom = 16.dp))

        Column(Modifier.fillMaxSize().padding(ShaderSpacing.PanelPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("04", style = ShaderType.Mono.copy(color = LocalShaderStyle.current.palette[0]))
                Spacer(Modifier.weight(1f))
                ShaderTag("Lesson · Bundle")
            }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    ShaderGlowText("Aurora shaders", style = ShaderType.Title.copy(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = ShaderType.Display.fontWeight))
                    Text("Living colour, written in AGSL.", style = ShaderType.Body)
                }
                Spacer(Modifier.width(ShaderSpacing.M))
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(ShaderShapes.Pill)
                        .drawBehind { drawRect(ShaderColors.Panel) }
                        .shimmerBorder(ShaderShapes.Pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(20.dp), tint = ShaderColors.ContentPrimary)
                }
            }
        }
    }
}

/** A small foil card, tilting gently on its own: the style in one glance. */
@Composable
private fun FloatingFoilCard(modifier: Modifier) {
    val clock = rememberMotionClock()
    Box(
        modifier
            .width(112.dp)
            .graphicsLayer {
                val a = clock.value / ShaderMotion.FoilDriftSeconds * 2f * PI.toFloat()
                rotationZ = -8f + 3f * sin(a)
                rotationY = 18f * sin(a * 1.3f)
                cameraDistance = 10f * density
            },
    ) {
        ShaderHoloCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
            Text("LUMEN", style = ShaderType.Caption.copy(color = ShaderColors.ContentPrimary, fontSize = 8.sp, lineHeight = 10.sp))
        }
    }
}
