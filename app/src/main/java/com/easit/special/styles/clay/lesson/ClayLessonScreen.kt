package com.easit.special.styles.clay.lesson

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.LessonTab
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.sample
import com.easit.special.styles.clay.ClayBackground
import com.easit.special.styles.clay.ClayButton
import com.easit.special.styles.clay.ClayColors
import com.easit.special.styles.clay.ClayIconButton
import com.easit.special.styles.clay.ClayInset
import com.easit.special.styles.clay.ClayMotion
import com.easit.special.styles.clay.ClayRecipe
import com.easit.special.styles.clay.ClaySegmented
import com.easit.special.styles.clay.ClayShapes
import com.easit.special.styles.clay.ClayShowcase
import com.easit.special.styles.clay.ClaySpacing
import com.easit.special.styles.clay.ClayStyle
import com.easit.special.styles.clay.ClaySurface
import com.easit.special.styles.clay.ClayType
import com.easit.special.styles.clay.LocalClayStyle
import com.easit.special.styles.clay.claySquash
import com.easit.special.styles.clay.rememberClaySquish
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Claymorphism, taught: the live smart-home screen, plus a panel to tune the recipe
 * (including a trap), move the light around a lump of clay, and slow the jelly down.
 */
@Composable
fun ClayLessonScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onBundle: () -> Unit = {}) {
    var style by remember { mutableStateOf(ClayStyle.Default) }
    var speed by remember { mutableFloatStateOf(1f) }
    var tab by remember { mutableStateOf(LessonTab.Tune) }
    var panelOpen by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }

    val jelly = remember { spring<Float>(ClayMotion.JellyDamping, ClayMotion.JellyStiffness) }
    val settleMillis = remember(jelly) { jelly.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 84.dp
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier.fillMaxSize()) {
        ClayBackground()
        CompositionLocalProvider(LocalClayStyle provides style, LocalMotionScale provides 1f / speed) {
            AnimatedContent(
                targetState = panelOpen && tab == LessonTab.Anatomy,
                transitionSpec = { (fadeIn(tween(300, 120)) + scaleIn(tween(300, 120), 0.94f)) togetherWith fadeOut(tween(160)) },
                label = "stage",
            ) { anatomy ->
                if (anatomy) {
                    ClayLightView(
                        style = style,
                        onLightAngle = { style = style.copy(lightAngle = it) },
                        modifier = Modifier.padding(top = topInset, bottom = bottomInset + 322.dp),
                    )
                } else {
                    ClayShowcase(replayKey = replayKey, contentPadding = PaddingValues(top = topInset))
                }
            }
        }

        // The lesson's own chrome keeps the house recipe whatever the learner tunes.
        CompositionLocalProvider(LocalClayStyle provides ClayStyle.Default) {
            TopBar(panelOpen, onBack, onBundle = onBundle, onTogglePanel = { panelOpen = !panelOpen })
            AnimatedVisibility(
                visible = panelOpen,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(spring(0.55f, 420f)) { it } + fadeIn(tween(80)),
                exit = slideOutVertically(spring(1f, 700f)) { it } + fadeOut(tween(200, 80)),
            ) {
                ClaySurface(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(ClaySpacing.M),
                    shape = RoundedCornerShape(36.dp),
                ) {
                    Column(Modifier.padding(ClaySpacing.Xl)) {
                        ClaySegmented(LessonTab.entries, tab, { it.label }, { tab = it }, height = 48.dp)
                        Spacer(Modifier.height(ClaySpacing.L))
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                (fadeIn(tween(140, 60)) + slideInHorizontally(spring(0.55f, 500f)) { direction * it / 4 }) togetherWith
                                    (fadeOut(tween(90)) + slideOutHorizontally { -direction * it / 4 }) using
                                    SizeTransform(clip = false)
                            },
                            label = "lessonTab",
                        ) { current ->
                            when (current) {
                                LessonTab.Tune -> TunePanel(style, onStyle = { style = it })
                                LessonTab.Anatomy -> AnatomyNotes(style)
                                LessonTab.Motion -> MotionPanel(
                                    style = style,
                                    speed = speed,
                                    onSpeed = { speed = it },
                                    settleMillis = (settleMillis / speed).roundToInt(),
                                    playhead = { playhead.value },
                                    onReleased = {
                                        scope.launch {
                                            playhead.snapTo(0f)
                                            playhead.animateTo(1f, tween((settleMillis / speed).roundToInt(), easing = LinearEasing))
                                        }
                                    },
                                    onReplay = { replayKey++ },
                                )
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
            .drawBehind {
                // A soft wash of the table colour so scrolling clay slides under, not through.
                drawRect(Brush.verticalGradient(0.6f to ClayColors.Background, 1f to ClayColors.Background.copy(alpha = 0f)))
            }
            .statusBarsPadding()
            .padding(start = ClaySpacing.Gutter, end = ClaySpacing.Gutter, top = ClaySpacing.M, bottom = ClaySpacing.Xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClayIconButton(onClick = onBack, contentDescription = "Back") {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = ClayColors.Ink)
        }
        ClayIconButton(onClick = onBundle, contentDescription = "Get the bundle") {
            Icon(Icons.Rounded.Share, null, tint = ClayColors.Ink)
        }
        Spacer(Modifier.weight(1f))
        ClayButton(
            text = if (panelOpen) "Close" else "Take it apart",
            onClick = onTogglePanel,
            icon = if (panelOpen) Icons.Rounded.Close else Icons.Rounded.Settings,
            tone = if (panelOpen) ClayColors.Milk else ClayColors.Peach,
        )
    }
}

@Composable
private fun TunePanel(style: ClayStyle, onStyle: (ClayStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ClayLessonSlider("Depth", "${style.depth.value.roundToInt()} dp", style.depth.value, 0f..28f, {
            onStyle(style.copy(depth = it.dp))
        })
        ClayLessonSlider("Highlight", "${(style.highlight * 100).roundToInt()}%", style.highlight, 0f..1f, {
            onStyle(style.copy(highlight = it))
        })
        ClayLessonSlider("Shade", "${(style.shade * 100).roundToInt()}%", style.shade, 0f..0.8f, {
            onStyle(style.copy(shade = it))
        })
        ClayLessonSlider("Radius", "${style.radius.value.roundToInt()} dp", style.radius.value, 0f..48f, {
            onStyle(style.copy(radius = it.dp))
        })
        ClayLessonSlider("Squish", "${(style.squish * 100).roundToInt()}%", style.squish, 0f..0.3f, {
            onStyle(style.copy(squish = it))
        })
        ClayLessonSlider("Light", "${style.lightAngle.roundToInt()}°", style.lightAngle, 0f..360f, {
            onStyle(style.copy(lightAngle = it))
        }, tone = ClayColors.Butter)
        ClayLessonSlider("Tint", "${(style.tint * 100).roundToInt()}%", style.tint, 0f..1f, {
            onStyle(style.copy(tint = it))
        }, tone = ClayColors.Lilac)
        Spacer(Modifier.height(ClaySpacing.S))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = insight(style),
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(90)) },
                modifier = Modifier.weight(1f),
                label = "insight",
            ) { text ->
                Text(text, style = ClayType.Body.copy(fontSize = ClayType.Caption.fontSize, lineHeight = ClayType.Caption.lineHeight, color = ClayColors.Ink))
            }
            Spacer(Modifier.width(ClaySpacing.M))
            ClayButton("Reset", onClick = { onStyle(ClayStyle.Default) }, icon = Icons.Rounded.Refresh, tone = ClayColors.Milk)
        }
    }
}

/** What the current recipe teaches, in one line. The tint slider is the trap. */
private fun insight(style: ClayStyle): String = when {
    style.tint < 0.4f -> "Grey shadow: clay turns to dirty plastic. Tint it from the fill."
    style.radius.value < 16f -> "Too sharp: clay is squeezed, never cut."
    style.depth.value < 4f -> "No depth: just a flat pastel shape now."
    style.highlight < 0.25f -> "No highlight: the lit edge goes dull and heavy."
    style.shade < 0.08f -> "No inner shade: the lump loses its roundness."
    style.shade > 0.6f -> "Heavy shade reads as dirt, not roundness."
    style.depth.value > 22f -> "Too deep: things float away from the table."
    style.squish > 0.22f -> "Too squishy: presses feel like pudding."
    style.squish < 0.03f -> "No squish: it looks soft but feels hard."
    angleFrom(style.lightAngle, ClayStyle.Default.lightAngle) > 20f ->
        "Light from the ${compass(style.lightAngle)}: every layer follows. One light per screen."
    style == ClayStyle.Default -> "The house recipe: puffy, pastel, lit from the top-left."
    else -> "Still clay. Tap Reset to compare."
}

private fun angleFrom(a: Float, b: Float): Float {
    val d = abs(a - b) % 360f
    return if (d > 180f) 360f - d else d
}

@Composable
private fun AnatomyNotes(style: ClayStyle) {
    val depth = style.depth.value
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Note("1", "Shadow", "${depth.roundToInt()} dp away from the light, ${(depth * ClayRecipe.ShadowBlur).roundToInt()} blur, fill-tinted")
        Note("2", "Fill", "One flat pastel, ${style.radius.value.roundToInt()} dp corners")
        Note("3", "Highlight", "${(style.highlight * 100).roundToInt()}% white, inside the lit edge")
        Note("4", "Shade", "${(style.shade * 100).roundToInt()}% deep tone, inside the far edge")
        Note("☀", "Light", "${style.lightAngle.roundToInt()}° from the ${compass(style.lightAngle)}")
        Spacer(Modifier.height(ClaySpacing.Xs))
        Text(
            "Drag the sun: three layers answer to one light. Tap the clay to build it again.",
            style = ClayType.Caption,
        )
    }
}

@Composable
private fun Note(number: String, name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp).background(ClayColors.Peach.fill, CircleShape), contentAlignment = Alignment.Center) {
            Text(number, style = ClayType.Caption.copy(color = ClayColors.Ink, fontWeight = ClayType.Label.fontWeight))
        }
        Spacer(Modifier.width(10.dp))
        Text(name, style = ClayType.Label.copy(fontSize = ClayType.Caption.fontSize), modifier = Modifier.width(76.dp))
        Text(detail, style = ClayType.Caption, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MotionPanel(
    style: ClayStyle,
    speed: Float,
    onSpeed: (Float) -> Unit,
    settleMillis: Int,
    playhead: () -> Float?,
    onReleased: () -> Unit,
    onReplay: () -> Unit,
) {
    Column {
        Text("Speed", style = ClayType.Label)
        Spacer(Modifier.height(ClaySpacing.S))
        ClaySegmented(LessonSpeeds, speed, { speedLabel(it) }, onSpeed, height = 44.dp)
        Spacer(Modifier.height(ClaySpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Jelly spring", style = ClayType.Label, modifier = Modifier.weight(1f))
            Text("ζ ${ClayMotion.JellyDamping} · k ${ClayMotion.JellyStiffness.roundToInt()}", style = ClayType.Caption)
        }
        Spacer(Modifier.height(ClaySpacing.S))
        ClayInset(Modifier.fillMaxWidth(), ClayShapes.Inner) {
            MotionCurve(
                spec = spring(ClayMotion.JellyDamping, ClayMotion.JellyStiffness),
                playhead = playhead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .padding(ClaySpacing.S),
                lineColor = ClayColors.Ink,
                guideColor = ClayColors.InkSoft.copy(alpha = 0.35f),
                accent = ClayColors.Peach.deep,
            )
        }
        Spacer(Modifier.height(ClaySpacing.S))
        Text(
            "Wobbles past rest twice, settles in $settleMillis ms. Press squashes fast; release rides this curve.",
            style = ClayType.Caption,
        )
        Spacer(Modifier.height(ClaySpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The test button runs at the chosen speed with the learner's own squish.
            CompositionLocalProvider(LocalClayStyle provides style.copy(radius = ClayStyle.Default.radius), LocalMotionScale provides 1f / speed) {
                SquishTester(onReleased, Modifier.weight(1f))
            }
            Spacer(Modifier.width(ClaySpacing.M))
            ClayIconButton(onClick = onReplay, contentDescription = "Replay entrance", tone = ClayColors.Butter, size = 64.dp) {
                Icon(Icons.Rounded.Refresh, null, Modifier.size(26.dp), tint = ClayColors.Ink)
            }
        }
    }
}

/** A big, soft button to press and hold. Letting go runs the playhead along the curve. */
@Composable
private fun SquishTester(onReleased: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val squish = rememberClaySquish(interaction)
    val released by rememberUpdatedState(onReleased)
    LaunchedEffect(interaction) {
        interaction.interactions.collect { if (it is PressInteraction.Release) released() }
    }
    ClaySurface(
        modifier = modifier
            .height(64.dp)
            .claySquash(squish, amount = 1.4f)
            .clickable(interaction, null, role = Role.Button) {},
        tone = ClayColors.Peach,
        shape = ClayShapes.Pill,
        lift = { 1f - (1f - ClayMotion.PressLift) * squish().coerceIn(0f, 1f) },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Press and hold me", style = ClayType.Label)
        }
    }
}
