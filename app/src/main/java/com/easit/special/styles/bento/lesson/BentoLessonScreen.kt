package com.easit.special.styles.bento.lesson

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
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.LessonTab
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.sample
import com.easit.special.styles.bento.BentoButton
import com.easit.special.styles.bento.BentoColors
import com.easit.special.styles.bento.BentoGeometry
import com.easit.special.styles.bento.BentoIconButton
import com.easit.special.styles.bento.BentoMotion
import com.easit.special.styles.bento.BentoPage
import com.easit.special.styles.bento.BentoRadius
import com.easit.special.styles.bento.BentoSegmented
import com.easit.special.styles.bento.BentoShapes
import com.easit.special.styles.bento.BentoShowcase
import com.easit.special.styles.bento.BentoSpacing
import com.easit.special.styles.bento.BentoStyle
import com.easit.special.styles.bento.BentoTone
import com.easit.special.styles.bento.BentoType
import com.easit.special.styles.bento.LocalBentoStyle
import com.easit.special.styles.bento.LocalBentoTone
import com.easit.special.styles.bento.rememberBentoGridState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Bento motion, taught: the live dashboard, plus a night sheet to tune the grid
 * (including a trap), see its layout spec drawn over it, and slow the wave down.
 */
@Composable
fun BentoLessonScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onBundle: () -> Unit = {}) {
    var style by remember { mutableStateOf(BentoStyle.Default) }
    var speed by remember { mutableFloatStateOf(1f) }
    var tab by remember { mutableStateOf(LessonTab.Tune) }
    var panelOpen by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }
    val specGrid = rememberBentoGridState()

    val place = remember(style.stiffness) { spring<Float>(BentoMotion.PlaceDamping, style.stiffness) }
    val settleMillis = remember(place) { place.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 68.dp
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier.fillMaxSize()) {
        BentoPage()
        CompositionLocalProvider(LocalBentoStyle provides style, LocalMotionScale provides 1f / speed) {
            AnimatedContent(
                targetState = panelOpen && tab == LessonTab.Anatomy,
                transitionSpec = { fadeIn(tween(260, 120)) togetherWith fadeOut(tween(160)) },
                label = "stage",
            ) { spec ->
                if (spec) {
                    BentoGridSpecView(specGrid, Modifier.padding(top = topInset, bottom = bottomInset + 250.dp))
                } else {
                    BentoShowcase(
                        replayKey = replayKey,
                        contentPadding = PaddingValues(top = topInset, bottom = if (panelOpen) 420.dp else 0.dp),
                    )
                }
            }
        }

        // The lesson's own chrome keeps the house recipe and real time, whatever the learner tunes.
        CompositionLocalProvider(LocalBentoStyle provides BentoStyle.Default, LocalMotionScale provides 1f) {
            TopBar(panelOpen, onBack, onBundle = onBundle, onTogglePanel = { panelOpen = !panelOpen })
            AnimatedVisibility(
                visible = panelOpen,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(spring(BentoMotion.PlaceDamping, BentoMotion.PlaceStiffness)) { it } + fadeIn(tween(120)),
                exit = slideOutVertically(spring(1f, 700f)) { it } + fadeOut(tween(160)),
            ) {
                CompositionLocalProvider(LocalBentoTone provides BentoTone.Night) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(BentoSpacing.M)
                            .background(BentoColors.Night, BentoShapes.Sheet)
                            .padding(BentoSpacing.Xl),
                    ) {
                        BentoSegmented(LessonTab.entries, tab, { it.label }, { tab = it }, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(BentoSpacing.L))
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                (fadeIn(tween(200, 80)) + slideInHorizontally(spring(0.8f, 500f)) { direction * it / 5 }) togetherWith
                                    (fadeOut(tween(100)) + slideOutHorizontally { -direction * it / 5 }) using
                                    SizeTransform(clip = false)
                            },
                            label = "lessonTab",
                        ) { current ->
                            when (current) {
                                LessonTab.Tune -> TunePanel(style, onStyle = { style = it })
                                LessonTab.Anatomy -> AnatomyNotes(style, specGrid.geometry)
                                LessonTab.Motion -> MotionPanel(
                                    style = style,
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

@Composable
private fun TopBar(panelOpen: Boolean, onBack: () -> Unit, onBundle: () -> Unit, onTogglePanel: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            // The page fades under the bar, so scrolled tiles slip away rather than collide.
            .background(Brush.verticalGradient(0.75f to BentoColors.Page, 1f to BentoColors.Page.copy(alpha = 0f)))
            .statusBarsPadding()
            .padding(start = BentoSpacing.Gutter, end = BentoSpacing.Gutter, top = BentoSpacing.S, bottom = BentoSpacing.L),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BentoIconButton(onClick = onBack, contentDescription = "Back") {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(20.dp), tint = BentoColors.Ink)
        }
        BentoIconButton(onClick = onBundle, contentDescription = "Get the bundle") {
            Icon(Icons.Rounded.Share, null, Modifier.size(20.dp), tint = BentoColors.Ink)
        }
        Spacer(Modifier.weight(1f))
        BentoButton(
            text = if (panelOpen) "Close" else "Take it apart",
            onClick = onTogglePanel,
            icon = if (panelOpen) Icons.Rounded.Close else Icons.Rounded.Settings,
            tone = if (panelOpen) BentoTone.Light else BentoTone.Night,
        )
    }
}

@Composable
private fun TunePanel(style: BentoStyle, onStyle: (BentoStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BentoSpacing.S)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("COLUMNS", style = BentoType.Caption.copy(color = BentoColors.OnNightSecondary), modifier = Modifier.weight(1f))
            BentoSegmented(listOf(2, 3, 4), style.columns, { "$it" }, { onStyle(style.copy(columns = it)) }, Modifier.width(168.dp))
        }
        BentoSlider("Gap", "${style.gap.value.roundToInt()} dp", style.gap.value, 0f..24f, {
            onStyle(style.copy(gap = it.roundToInt().dp))
        })
        BentoSlider("Corner radius", "${style.radius.value.roundToInt()} dp", style.radius.value, 0f..40f, {
            onStyle(style.copy(radius = it.roundToInt().dp))
        })
        BentoSlider("Wave step", "${style.waveStepMillis} ms / cell", style.waveStepMillis.toFloat(), 0f..240f, {
            onStyle(style.copy(waveStepMillis = it.roundToInt()))
        })
        BentoSlider("Spring stiffness", "${style.stiffness.roundToInt()}", style.stiffness, 80f..1500f, {
            onStyle(style.copy(stiffness = (it / 10f).roundToInt() * 10f))
        })
        BentoSlider("Gap jitter", "${"%.1f".format(style.gapJitter.value)} dp", style.gapJitter.value, 0f..12f, {
            onStyle(style.copy(gapJitter = it.dp))
        })
        Spacer(Modifier.height(BentoSpacing.Xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = insight(style),
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
                modifier = Modifier.weight(1f),
                label = "insight",
            ) { text ->
                Text(text, style = BentoType.Label.copy(color = BentoColors.OnNight, lineHeight = BentoType.Body.lineHeight))
            }
            Spacer(Modifier.width(BentoSpacing.M))
            BentoButton("Reset", onClick = { onStyle(BentoStyle.Default) }, tone = BentoTone.Light, icon = Icons.Rounded.Refresh)
        }
    }
}

/** What the current recipe teaches, in one line. Gap jitter and a slow wave are the traps. */
private fun insight(style: BentoStyle): String = when {
    style.gapJitter.value > 1f -> "Uneven gaps: the grid stops reading as one object."
    style.waveStepMillis > 120 -> "A slow wave makes people wait for their own data."
    style.gap.value < 4f -> "No gutter: the tiles fuse into one slab."
    style.gap.value > 18f -> "Gutters this wide scatter the grid into a list."
    style.radius.value < 12f -> "Sharp corners at this size read as a spreadsheet."
    style.radius.value > 32f -> "Corners this round turn small tiles into pills."
    style.waveStepMillis < 12 -> "No stagger: everything pops at once and the ripple is gone."
    style.stiffness < 180f -> "A soft spring: opening a tile feels like wading."
    style.stiffness > 900f -> "Too stiff: tiles snap and the eye loses the reflow."
    style.columns == 2 -> "Two columns: bigger tiles, and wide spans clamp to fit."
    style.columns == 3 -> "Three columns: spans clamp and neighbours grow into the holes."
    style == BentoStyle.Default -> "The house recipe: tight gaps, soft corners, one ripple."
    else -> "Still bento. Tap Reset to compare."
}

@Composable
private fun AnatomyNotes(style: BentoStyle, geometry: BentoGeometry?) {
    val cell = geometry?.let { with(LocalDensity.current) { it.cellWidth.toDp().value.roundToInt() } }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Note("1", "Columns", if (cell != null) "${style.columns} × $cell dp, all equal" else "${style.columns}, all equal")
        Note("2", "Rows", "Square: a row is as tall as a column is wide")
        Note("3", "Gap", "${style.gap.value.roundToInt()} dp, both ways, everywhere")
        Note("4", "Radius", "${style.radius.value.roundToInt()} dp tiles · ${BentoRadius.Inner.value.roundToInt()} dp inside")
        Note("5", "Spans", "1×1 · 2×1 · 1×2 · 2×2 · open = full width")
        Spacer(Modifier.height(BentoSpacing.Xs))
        Text(
            "Every tile snaps to the grid. Holes don't exist: a neighbour grows to fill them.",
            style = BentoType.Label.copy(color = BentoColors.OnNightSecondary, lineHeight = BentoType.Body.lineHeight),
        )
    }
}

@Composable
private fun Note(number: String, name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, style = BentoType.Label.copy(color = BentoColors.Accent), modifier = Modifier.width(20.dp))
        Text(name.uppercase(), style = BentoType.Caption.copy(color = BentoColors.OnNightSecondary), modifier = Modifier.width(76.dp))
        Text(detail, style = BentoType.Label.copy(color = BentoColors.OnNight), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MotionPanel(
    style: BentoStyle,
    speed: Float,
    onSpeed: (Float) -> Unit,
    settleMillis: Int,
    playhead: () -> Float?,
    onReplay: () -> Unit,
) {
    Column {
        Text("SPEED", style = BentoType.Caption.copy(color = BentoColors.OnNightSecondary))
        Spacer(Modifier.height(BentoSpacing.S))
        BentoSegmented(LessonSpeeds, speed, ::speedLabel, onSpeed, Modifier.fillMaxWidth())
        Spacer(Modifier.height(BentoSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("PLACE SPRING", style = BentoType.Caption.copy(color = BentoColors.OnNightSecondary), modifier = Modifier.weight(1f))
            Text(
                "ζ ${BentoMotion.PlaceDamping} · k ${style.stiffness.roundToInt()}",
                style = BentoType.Label.copy(color = BentoColors.OnNight),
            )
        }
        Spacer(Modifier.height(BentoSpacing.S))
        Box(Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.06f), BentoShapes.Inner)) {
            MotionCurve(
                spec = spring(BentoMotion.PlaceDamping, style.stiffness),
                playhead = playhead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .padding(BentoSpacing.S),
                lineColor = BentoColors.OnNight,
                guideColor = BentoColors.OnNight.copy(alpha = 0.25f),
                accent = BentoColors.Accent,
            )
        }
        Spacer(Modifier.height(BentoSpacing.S))
        Text(
            "One spring moves everything: the wave, the reflow, a tile opening. It settles in $settleMillis ms, " +
                "and the wave travels ${(style.waveStepMillis / speed).roundToInt()} ms per cell.",
            style = BentoType.Label.copy(color = BentoColors.OnNightSecondary, lineHeight = BentoType.Body.lineHeight),
        )
        Spacer(Modifier.height(BentoSpacing.L))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BentoButton("Replay from the centre", onClick = onReplay, tone = BentoTone.Accent, icon = Icons.Rounded.Refresh)
        }
    }
}
