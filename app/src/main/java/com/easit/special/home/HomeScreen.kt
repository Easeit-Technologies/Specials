package com.easit.special.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.styles.glass.AuroraBackground
import com.easit.special.styles.glass.GlassCard
import com.easit.special.styles.glass.GlassColors
import com.easit.special.styles.glass.GlassScene
import com.easit.special.styles.glass.GlassShapes
import com.easit.special.styles.glass.GlassSpacing
import com.easit.special.styles.glass.GlassSurface
import com.easit.special.styles.glass.GlassType
import com.easit.special.styles.glass.glassEntrance

private class UpcomingStyle(val number: String, val name: String, val line: String)

private val Upcoming = listOf(
    UpcomingStyle("02", "Neo-brutalism", "Hard shadows, loud type, snappy overshoot."),
    UpcomingStyle("03", "Kinetic type", "Letters that move with meaning."),
    UpcomingStyle("04", "Aurora shaders", "Living gradients written in AGSL."),
    UpcomingStyle("05", "Claymorphism", "Soft, squishy, pressable depth."),
    UpcomingStyle("06", "Bento motion", "Grids that choreograph themselves."),
)

/**
 * The catalogue of styles. [styleTile] wraps the glassmorphism tile so the app
 * can attach a shared-element transition to it.
 */
@Composable
fun HomeScreen(
    onOpenGlass: () -> Unit,
    modifier: Modifier = Modifier,
    styleTile: Modifier = Modifier,
) {
    GlassScene(modifier.fillMaxSize(), backdrop = { AuroraBackground() }) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = GlassSpacing.Gutter),
        ) {
            Spacer(Modifier.height(40.dp))
            Column(Modifier.glassEntrance(0)) {
                Text("SPECIAL", style = GlassType.Caption.copy(letterSpacing = 4.sp, color = GlassColors.ContentSecondary))
                Spacer(Modifier.height(GlassSpacing.M))
                Text(
                    "Motion and style,\ntaken apart.",
                    style = GlassType.Display.copy(fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1.2).sp),
                )
                Spacer(Modifier.height(GlassSpacing.M))
                Text(
                    "Learn a style, tune it live, then hand the bundle to your AI and get the same UI back.",
                    style = GlassType.Body,
                )
            }
            Spacer(Modifier.height(GlassSpacing.Huge))

            GlassCard(
                modifier = styleTile.fillMaxWidth().glassEntrance(1),
                onClick = onOpenGlass,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("01", style = GlassType.Caption.copy(color = GlassColors.Accent))
                    Spacer(Modifier.weight(1f))
                    Text("LESSON · BUNDLE", style = GlassType.Caption)
                }
                Spacer(Modifier.height(GlassSpacing.Xl))
                PaneStackIllustration(Modifier.fillMaxWidth().height(96.dp))
                Spacer(Modifier.height(GlassSpacing.Xl))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Glassmorphism", style = GlassType.Title.copy(fontSize = 24.sp, lineHeight = 30.sp))
                        Text("Frosted panes over living colour.", style = GlassType.Body)
                    }
                    GlassSurface(Modifier.size(44.dp), shape = GlassShapes.Pill) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GlassColors.ContentPrimary,
                            modifier = Modifier.align(Alignment.Center).size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(GlassSpacing.Xxl))
            Text("COMING NEXT", style = GlassType.Caption, modifier = Modifier.glassEntrance(2))
            Spacer(Modifier.height(GlassSpacing.M))
            Column(verticalArrangement = Arrangement.spacedBy(GlassSpacing.M)) {
                Upcoming.forEachIndexed { i, style ->
                    GlassCard(
                        Modifier
                            .fillMaxWidth()
                            .glassEntrance(3 + i),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.alpha(0.72f)) {
                            Text(style.number, style = GlassType.Caption, modifier = Modifier.width(32.dp))
                            Column(Modifier.weight(1f)) {
                                Text(style.name, style = GlassType.Label.copy(fontSize = 16.sp))
                                Spacer(Modifier.height(2.dp))
                                Text(style.line, style = GlassType.Caption.copy(letterSpacing = GlassType.Label.letterSpacing))
                            }
                            Text("SOON", style = GlassType.Caption)
                        }
                    }
                }
            }
            Spacer(Modifier.navigationBarsPadding().height(GlassSpacing.Huge))
        }
    }
}

/** Three offset panes: the style in one glance. */
@Composable
private fun PaneStackIllustration(modifier: Modifier) {
    Box(
        modifier.drawBehind {
            val pane = Size(size.width * 0.46f, size.height * 0.62f)
            val radius = CornerRadius(14.dp.toPx())
            listOf(0.08f, 0.28f, 0.48f).forEachIndexed { i, x ->
                val topLeft = Offset(size.width * x, size.height * (0.05f + 0.15f * i))
                drawRoundRect(Color.White.copy(alpha = 0.07f + 0.05f * i), topLeft, pane, radius)
                drawRoundRect(
                    Color.White.copy(alpha = 0.22f + 0.1f * i),
                    topLeft,
                    pane,
                    radius,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()),
                )
            }
        },
    )
}
