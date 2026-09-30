package com.easit.special.styles.bento

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.motionSpring
import com.easit.special.core.motion.rememberMotionClock
import kotlinx.coroutines.delay

/**
 * The home-screen tile for this style, drawn in the style: a page-coloured card
 * holding a small bento that waves in and then keeps reflowing itself through
 * three layouts. Full width, about 250 dp tall.
 */
@Composable
fun BentoCatalogTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) BentoMotion.PressScale else 1f,
        animationSpec = motionSpring(BentoMotion.PressDamping, BentoMotion.PressStiffness),
        label = "press",
    )
    Column(
        modifier
            .graphicsLayer {
                scaleX = press
                scaleY = press
            }
            .clip(BentoShapes.Sheet)
            .background(BentoColors.Page)
            .clickable(interaction, indication = null, role = Role.Button, onClickLabel = "Open the Bento motion lesson", onClick = onClick)
            .padding(BentoSpacing.L),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("06", style = BentoType.Label.copy(fontWeight = BentoType.Title.fontWeight))
            Spacer(Modifier.weight(1f))
            Text(
                "LESSON · BUNDLE",
                style = BentoType.Caption.copy(color = BentoColors.Ink),
                modifier = Modifier
                    .background(BentoColors.Track, BentoShapes.Pill)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(BentoSpacing.M))
        MiniBento(Modifier.fillMaxWidth())
        Spacer(Modifier.height(BentoSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bento motion", style = BentoType.Display.copy(fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.6).sp))
                Text("Grids that choreograph themselves.", style = BentoType.Body.copy(color = BentoColors.InkSecondary))
            }
            Spacer(Modifier.width(BentoSpacing.M))
            Box(Modifier.size(44.dp).background(BentoColors.Night, BentoShapes.Pill), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(20.dp), tint = BentoColors.OnNight)
            }
        }
    }
}

/** Five tiles, three layouts that each close up into two clean rows. */
private val MiniLayouts = listOf(
    listOf("chart" to BentoSpan.Large, "music" to BentoSpan.Small, "ring" to BentoSpan.Small, "sun" to BentoSpan.Small, "map" to BentoSpan.Small),
    listOf("music" to BentoSpan.Wide, "chart" to BentoSpan.Wide, "ring" to BentoSpan.Small, "sun" to BentoSpan.Small, "map" to BentoSpan.Wide),
    listOf("ring" to BentoSpan.Tall, "chart" to BentoSpan.Wide, "map" to BentoSpan.Small, "sun" to BentoSpan.Small, "music" to BentoSpan.Wide),
)

private const val MiniHoldMillis = 2600L

@Composable
private fun MiniBento(modifier: Modifier) {
    val state = rememberBentoGridState()
    var layout by remember { mutableIntStateOf(0) }
    val scale = LocalMotionScale.current
    LaunchedEffect(scale) {
        while (!isReducedMotion()) {
            delay((MiniHoldMillis * scale).toLong())
            layout = (layout + 1) % MiniLayouts.size
        }
    }
    val chart = rememberBentoLive(state, "chart")
    // A sheet with 16 padding and 28 corners holds tiles with 12 corners: concentric.
    CompositionLocalProvider(LocalBentoStyle provides LocalBentoStyle.current.copy(radius = 12.dp, gap = 6.dp, columns = 4)) {
        BentoGrid(modifier, state, rowHeight = 54.dp) {
            MiniLayouts[layout].forEach { (id, span) ->
                key(id) {
                    val tone = when (id) {
                        "music" -> BentoTone.Night
                        "ring" -> BentoTone.Accent
                        else -> BentoTone.Light
                    }
                    BentoTile(Modifier.cell(id, span), tone = tone, contentPadding = PaddingValues(if (id == "map") 0.dp else 8.dp)) {
                        when (id) {
                            "chart" -> BentoLineChart(listOf(3f, 4f, 3.4f, 5.2f, 4.6f, 6.4f, 7f), { chart.value }, Modifier.fillMaxSize())
                            "music" -> BentoEqualizer(true, Modifier.align(Alignment.Center))
                            "ring" -> BentoRings(listOf(0.72f), { chart.value }, Modifier.fillMaxSize(), stroke = 4.dp)
                            "sun" -> {
                                Text("21°", style = BentoType.Title)
                                BentoSun(Modifier.size(12.dp).align(Alignment.TopEnd))
                            }
                            "map" -> MiniMap()
                        }
                    }
                }
            }
        }
    }
}

/** Two streets and a pulse: a map, at thumbnail size. */
@Composable
private fun MiniMap() {
    val clock = rememberMotionClock()
    Canvas(Modifier.fillMaxSize().background(BentoColors.Track)) {
        val street = 5.dp.toPx()
        drawLine(BentoColors.Tile, Offset(size.width * 0.3f, 0f), Offset(size.width * 0.3f, size.height), street)
        drawLine(BentoColors.Tile, Offset(0f, size.height * 0.62f), Offset(size.width, size.height * 0.62f), street)
        drawLine(BentoColors.Tile, Offset(0f, size.height), Offset(size.width, 0f), street * 0.7f, cap = StrokeCap.Round)
        val you = Offset(size.width * 0.3f, size.height * 0.62f)
        val t = (clock.value / BentoMotion.PulseSeconds) % 1f
        drawCircle(BentoColors.Accent.copy(alpha = 0.35f * (1f - t)), 4.dp.toPx() + 12.dp.toPx() * t, you)
        drawCircle(BentoColors.Tile, 5.5.dp.toPx(), you)
        drawCircle(BentoColors.Accent, 4.dp.toPx(), you)
    }
}
