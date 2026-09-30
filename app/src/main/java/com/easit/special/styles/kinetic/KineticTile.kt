package com.easit.special.styles.kinetic

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.motionSpring
import kotlinx.coroutines.delay

private val TileWords = listOf("TYPE", "THAT", "MOVES.")

/**
 * The catalogue tile for kinetic type, drawn in the style: a black slab with square
 * corners where a huge word keeps rolling through "type that moves.", over a thin
 * marquee of the techniques inside. Full width, about 250 dp tall.
 */
@Composable
fun KineticTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val squeeze by animateFloatAsState(
        targetValue = if (pressed) KineticMotion.PressScale else 1f,
        animationSpec = motionSpring(KineticMotion.PressDamping, KineticMotion.PressStiffness),
        label = "press",
    )
    var index by remember { mutableIntStateOf(0) }
    val scale by rememberUpdatedState(LocalMotionScale.current)
    LaunchedEffect(Unit) {
        if (isReducedMotion()) return@LaunchedEffect
        while (true) {
            delay((KineticMotion.WordHoldMillis * 0.75f * scale).toLong())
            index++
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = squeeze
                scaleY = squeeze
            }
            .background(KineticColors.Ink)
            .border(KineticSpacing.Hairline, KineticColors.Line)
            .clickable(interaction, null, role = Role.Button, onClick = onClick)
            .padding(vertical = 18.dp),
    ) {
        val inset = Modifier.padding(horizontal = 18.dp)
        Row(inset, verticalAlignment = Alignment.CenterVertically) {
            BasicText("03", style = KineticType.Meta.copy(color = KineticColors.Accent))
            Spacer(Modifier.weight(1f))
            BasicText("LESSON · BUNDLE", style = KineticType.Meta)
        }
        Spacer(Modifier.height(KineticSpacing.L))
        val word = TileWords[index % TileWords.size]
        KineticRoll(
            word,
            style = KineticType.Display.copy(
                fontSize = 64.sp,
                lineHeight = 60.sp,
                letterSpacing = (-2.5).sp,
                color = if (word.endsWith(".")) KineticColors.Accent else KineticColors.Paper,
            ),
            enter = true,
            delayMillis = 200,
            modifier = inset,
        )
        Spacer(Modifier.height(KineticSpacing.M))
        KineticMarquee(
            "STAGGER — ROLL — ODOMETER — SCRAMBLE — MARQUEE — EMPHASIS — ",
            style = KineticType.Meta,
            speed = 24.dp,
        )
        Spacer(Modifier.height(KineticSpacing.Xl))
        Row(inset, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                BasicText(
                    "Kinetic type",
                    style = KineticType.Title.copy(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
                )
                BasicText("Letters that move with meaning.", style = KineticType.Body.copy(color = KineticColors.Muted))
            }
            Spacer(Modifier.width(KineticSpacing.M))
            Box(Modifier.size(44.dp).background(KineticColors.Accent), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = KineticColors.Ink, modifier = Modifier.size(20.dp))
            }
        }
    }
}
