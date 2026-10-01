package com.easit.special.playground

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.core.motion.motionSpring

/** The spring the tile sketches: lively enough that its overshoot reads at a glance. */
private val SketchSpring = SpringParams(dampingRatio = 0.4f, stiffness = 260f)

/**
 * The catalogue's way into the playground, drawn in the lab's own look (not one of
 * the styles): a dark hairline panel with one accent spring curve. Full width.
 */
@Composable
fun PlaygroundTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val squeeze by animateFloatAsState(if (pressed) 0.97f else 1f, motionSpring(0.7f, 1200f), label = "press")

    Column(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = squeeze
                scaleY = squeeze
            }
            .clip(LabShapes.Tile)
            .background(LabColors.Panel)
            .border(LabSpacing.Hairline, LabColors.HairlineStrong, LabShapes.Tile)
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("LAB", style = LabType.Mono.copy(color = LabColors.Accent, letterSpacing = 2.sp))
            Spacer(Modifier.weight(1f))
            Text("SPRING · EASING · EXPORT", style = LabType.Caption)
        }
        Spacer(Modifier.height(LabSpacing.L))
        SpringSketch(Modifier.fillMaxWidth().height(80.dp))
        Spacer(Modifier.height(LabSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Motion playground", style = LabType.Title.copy(fontSize = 24.sp, lineHeight = 30.sp))
                Text("Tune springs and curves, export to any platform.", style = LabType.Body.copy(fontSize = 15.sp, lineHeight = 22.sp))
            }
            Spacer(Modifier.width(LabSpacing.M))
            Box(
                Modifier
                    .size(44.dp)
                    .border(LabSpacing.Hairline, LabColors.HairlineStrong, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = LabColors.ContentPrimary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** A spring's curve on a faint grid, with strobe dots along it: the playground in one glance. */
@Composable
private fun SpringSketch(modifier: Modifier) {
    val seconds = remember { SketchSpring.settleSeconds() }
    Canvas(modifier) {
        val high = 1f + SketchSpring.overshoot.toFloat()
        fun x(f: Float) = f * size.width
        fun y(v: Float) = size.height - v / high * size.height
        val line = 1.dp.toPx()
        for (i in 1..3) drawLine(LabColors.Grid, Offset(x(i / 4f), 0f), Offset(x(i / 4f), size.height), line)
        drawLine(LabColors.Hairline, Offset(0f, y(0f)), Offset(size.width, y(0f)), line)
        drawLine(
            LabColors.HairlineStrong,
            Offset(0f, y(1f)),
            Offset(size.width, y(1f)),
            line,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
        )

        val steps = 120
        val path = Path()
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val point = Offset(x(f), y(SketchSpring.positionAt(f * seconds).toFloat()))
            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        drawPath(path, LabColors.Accent, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        for (i in 1..9) {
            val f = i / 10f
            val point = Offset(x(f), y(SketchSpring.positionAt(f * seconds).toFloat()))
            drawCircle(LabColors.Accent.copy(alpha = 0.2f + 0.06f * i), 3.dp.toPx(), point)
        }
    }
}
