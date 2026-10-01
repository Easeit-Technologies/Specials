package com.easit.special.styles.glass.lesson

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.LessonTab
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.sample
import com.easit.special.styles.glass.AuroraBackground
import com.easit.special.styles.glass.GlassButton
import com.easit.special.styles.glass.GlassChip
import com.easit.special.styles.glass.GlassColors
import com.easit.special.styles.glass.GlassIconButton
import com.easit.special.styles.glass.GlassMotion
import com.easit.special.styles.glass.GlassScene
import com.easit.special.styles.glass.GlassShapes
import com.easit.special.styles.glass.GlassShowcase
import com.easit.special.styles.glass.GlassSpacing
import com.easit.special.styles.glass.GlassStyle
import com.easit.special.styles.glass.GlassSurface
import com.easit.special.styles.glass.GlassType
import com.easit.special.styles.glass.LocalGlassStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The lesson's own chrome stays legible whatever the learner does to the recipe. */
private val ChromeStyle = GlassStyle.Default.copy(
    blur = 32.dp,
    shade = GlassColors.Base.copy(alpha = 0.62f),
    tintTop = Color.White.copy(alpha = 0.10f),
    tintBottom = Color.White.copy(alpha = 0.04f),
)

/**
 * Glassmorphism, taught: the live reference screen, plus a panel to tune the
 * recipe, take a pane apart layer by layer, and slow the motion down.
 */
@Composable
fun GlassLessonScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onBundle: () -> Unit = {}) {
    var style by remember { mutableStateOf(GlassStyle.Default) }
    var speed by remember { mutableFloatStateOf(1f) }
    var tab by remember { mutableStateOf(LessonTab.Tune) }
    var panelOpen by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }

    val entrance = remember { spring<Float>(GlassMotion.SurfaceDamping, GlassMotion.SurfaceStiffness) }
    val settleMillis = remember(entrance) { entrance.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 76.dp
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    CompositionLocalProvider(LocalGlassStyle provides style, LocalMotionScale provides 1f / speed) {
        GlassScene(modifier.fillMaxSize(), backdrop = { AuroraBackground() }) {
            AnimatedContent(
                targetState = panelOpen && tab == LessonTab.Anatomy,
                transitionSpec = { fadeIn(tween(420, 120)) togetherWith fadeOut(tween(220)) },
                label = "stage",
            ) { anatomy ->
                if (anatomy) {
                    AnatomyView(style, Modifier.padding(top = topInset, bottom = bottomInset + 330.dp))
                } else {
                    GlassShowcase(replayKey = replayKey, contentPadding = PaddingValues(top = topInset))
                }
            }

            CompositionLocalProvider(LocalMotionScale provides 1f, LocalGlassStyle provides ChromeStyle) {
                TopBar(
                    panelOpen = panelOpen,
                    onBack = onBack,
                    onBundle = onBundle,
                    onTogglePanel = { panelOpen = !panelOpen },
                )
                AnimatedVisibility(
                    visible = panelOpen,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically(spring(0.85f, 380f)) { it } + fadeIn(),
                    exit = slideOutVertically(spring(1f, 600f)) { it } + fadeOut(),
                ) {
                    GlassSurface(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(GlassSpacing.M),
                        shape = GlassShapes.Sheet,
                    ) {
                        Column(Modifier.padding(GlassSpacing.Xl)) {
                            LessonTabs(LessonTab.entries, tab, { it.label }, { tab = it })
                            Spacer(Modifier.height(GlassSpacing.Xl))
                            AnimatedContent(
                                targetState = tab,
                                transitionSpec = {
                                    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                    (fadeIn(tween(220, 80)) + slideInHorizontally { direction * it / 5 }) togetherWith
                                        (fadeOut(tween(120)) + slideOutHorizontally { -direction * it / 5 }) using
                                        SizeTransform(clip = false)
                                },
                                label = "lessonTab",
                            ) { current ->
                                when (current) {
                                    LessonTab.Tune -> TunePanel(style, onStyle = { style = it })
                                    LessonTab.Anatomy -> AnatomyNotes(style)
                                    LessonTab.Motion -> MotionPanel(
                                        speed = speed,
                                        onSpeed = { speed = it },
                                        settleMillis = (settleMillis / speed).roundToInt(),
                                        playhead = { playhead.value },
                                        onReplay = {
                                            replayKey++
                                            scope.launch {
                                                playhead.snapTo(0f)
                                                playhead.animateTo(1f, tween((settleMillis / speed).roundToInt(), easing = LinearEasing))
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(panelOpen: Boolean, onBack: () -> Unit, onBundle: () -> Unit, onTogglePanel: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = GlassSpacing.Gutter, vertical = GlassSpacing.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassIconButton(onClick = onBack, contentDescription = "Back") {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = GlassColors.ContentPrimary)
        }
        GlassIconButton(onClick = onBundle, contentDescription = "Get the bundle") {
            Icon(Icons.Rounded.Share, null, tint = GlassColors.ContentPrimary)
        }
        Spacer(Modifier.weight(1f))
        GlassButton(
            text = if (panelOpen) "Close" else "Take it apart",
            onClick = onTogglePanel,
            icon = if (panelOpen) Icons.Rounded.Close else Icons.Rounded.Settings,
        )
    }
}

@Composable
private fun TunePanel(style: GlassStyle, onStyle: (GlassStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(GlassSpacing.S)) {
        LessonSlider("Blur", "${style.blur.value.roundToInt()} dp", style.blur.value, 0f..48f, {
            onStyle(style.copy(blur = it.dp))
        })
        LessonSlider("Frost", "${(style.tintTop.alpha * 100).roundToInt()}%", style.tintTop.alpha, 0f..0.45f, {
            onStyle(style.copy(tintTop = Color.White.copy(alpha = it), tintBottom = Color.White.copy(alpha = it * 0.25f)))
        })
        LessonSlider("Vibrancy", "%.1f×".format(style.saturation), style.saturation, 0.6f..2.4f, {
            onStyle(style.copy(saturation = it))
        })
        LessonSlider("Edge light", "${(style.strokeTop.alpha * 100).roundToInt()}%", style.strokeTop.alpha, 0f..0.9f, {
            onStyle(style.copy(strokeTop = Color.White.copy(alpha = it), strokeBottom = Color.White.copy(alpha = it * 0.22f)))
        })
        LessonSlider("Grain", "${(style.grain * 100).roundToInt()}%", style.grain, 0f..0.16f, {
            onStyle(style.copy(grain = it))
        })
        Spacer(Modifier.height(GlassSpacing.Xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = insight(style),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                modifier = Modifier.weight(1f),
                label = "insight",
            ) { text ->
                Text(text, style = GlassType.Body.copy(fontSize = GlassType.Label.fontSize, lineHeight = GlassType.Caption.lineHeight * 1.2f))
            }
            Spacer(Modifier.width(GlassSpacing.M))
            GlassButton("Reset", onClick = { onStyle(GlassStyle.Default) }, icon = Icons.Rounded.Refresh)
        }
    }
}

/** What the current recipe teaches, in one line. */
private fun insight(style: GlassStyle): String = when {
    style.blur.value < 8f -> "Too little blur: the backdrop fights your text."
    style.tintTop.alpha > 0.32f -> "Heavy frost turns glass into milky plastic."
    style.saturation < 1.15f -> "No vibrancy boost: blurred colour turns muddy grey."
    style.strokeTop.alpha < 0.12f -> "No edge light: panes melt into the backdrop."
    style.tintTop.alpha < 0.03f -> "No frost: the pane reads as a hole, not glass."
    style == GlassStyle.Default -> "The house recipe: vivid, legible, still see-through."
    else -> "Balanced. Tap Reset to compare with the house recipe."
}

@Composable
private fun AnatomyNotes(style: GlassStyle) {
    Column {
        GlassAnatomy.asReversed().forEachIndexed { i, layer ->
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${GlassAnatomy.size - i}", style = GlassType.Label.copy(color = GlassColors.Accent), modifier = Modifier.width(22.dp))
                Text(layer.name, style = GlassType.Label, modifier = Modifier.weight(1f))
                Text(layer.detail(style), style = GlassType.Caption)
            }
        }
        Spacer(Modifier.height(GlassSpacing.M))
        Text(
            "Paint order matters: blur first, then light, then content. Tap the stack to put it back together.",
            style = GlassType.Caption.copy(letterSpacing = GlassType.Label.letterSpacing),
        )
    }
}

@Composable
private fun MotionPanel(
    speed: Float,
    onSpeed: (Float) -> Unit,
    settleMillis: Int,
    playhead: () -> Float?,
    onReplay: () -> Unit,
) {
    Column {
        LessonSectionTitle("Speed")
        Row(horizontalArrangement = Arrangement.spacedBy(GlassSpacing.S)) {
            LessonSpeeds.forEach { option ->
                GlassChip(
                    text = speedLabel(option),
                    selected = speed == option,
                    onClick = { onSpeed(option) },
                )
            }
        }
        Spacer(Modifier.height(GlassSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Entrance spring", style = GlassType.Label, modifier = Modifier.weight(1f))
            Text(
                "damping ${GlassMotion.SurfaceDamping} · stiffness ${GlassMotion.SurfaceStiffness.roundToInt()}",
                style = GlassType.Caption,
            )
        }
        Spacer(Modifier.height(GlassSpacing.S))
        GlassSurface(Modifier.fillMaxWidth(), shape = GlassShapes.Inner) {
            MotionCurve(
                spec = spring(GlassMotion.SurfaceDamping, GlassMotion.SurfaceStiffness),
                playhead = playhead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .padding(GlassSpacing.S),
                accent = GlassColors.Accent,
            )
        }
        Spacer(Modifier.height(GlassSpacing.S))
        Text(
            "Settles in $settleMillis ms. Each pane starts ${(GlassMotion.StaggerMillis / speed).roundToInt()} ms after the one before.",
            style = GlassType.Caption.copy(letterSpacing = GlassType.Label.letterSpacing),
        )
        Spacer(Modifier.height(GlassSpacing.L))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            GlassButton("Replay entrance", onClick = onReplay, icon = Icons.Rounded.Refresh)
        }
    }
}
