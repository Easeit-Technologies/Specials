package com.easit.special.styles.kinetic.lesson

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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.LessonTab
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.sample
import com.easit.special.styles.kinetic.KineticButton
import com.easit.special.styles.kinetic.KineticColors
import com.easit.special.styles.kinetic.KineticIconButton
import com.easit.special.styles.kinetic.KineticMotion
import com.easit.special.styles.kinetic.KineticPage
import com.easit.special.styles.kinetic.KineticScramble
import com.easit.special.styles.kinetic.KineticShowcase
import com.easit.special.styles.kinetic.KineticSpacing
import com.easit.special.styles.kinetic.KineticStyle
import com.easit.special.styles.kinetic.KineticTag
import com.easit.special.styles.kinetic.KineticType
import com.easit.special.styles.kinetic.LocalKineticStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The headline on the reference screen has this many letters; the Motion tab quotes its landing time. */
private const val HeadlineLetters = 13

/**
 * Kinetic type, taught: the live festival page, plus a panel to tune the entrance
 * recipe (including a trap), a timeline that takes one word apart letter by letter,
 * and slow motion for the rise spring.
 */
@Composable
fun KineticLessonScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onBundle: () -> Unit = {}) {
    var style by remember { mutableStateOf(KineticStyle.Default) }
    var speed by remember { mutableFloatStateOf(1f) }
    var tab by remember { mutableStateOf(LessonTab.Tune) }
    var panelOpen by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }
    var panelHeight by remember { mutableIntStateOf(0) }

    val entrance = remember(style.damping) { spring<Float>(style.damping, KineticMotion.RiseStiffness) }
    val settleMillis = remember(entrance) { entrance.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val density = LocalDensity.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 80.dp
    val stageBottom = with(density) { panelHeight.toDp() }

    Box(modifier.fillMaxSize()) {
        KineticPage()
        CompositionLocalProvider(LocalKineticStyle provides style, LocalMotionScale provides 1f / speed) {
            AnimatedContent(
                targetState = panelOpen && tab == LessonTab.Anatomy,
                transitionSpec = { fadeIn(tween(220, 120)) togetherWith fadeOut(tween(140)) },
                label = "stage",
            ) { timeline ->
                if (timeline) {
                    KineticTimelineView(style, Modifier.padding(top = topInset, bottom = stageBottom))
                } else {
                    KineticShowcase(replayKey = replayKey, contentPadding = PaddingValues(top = topInset))
                }
            }
        }

        // The lesson's own chrome keeps the house recipe, at full speed, whatever the learner tunes.
        TopBar(panelOpen, onBack, onBundle = onBundle, onTogglePanel = { panelOpen = !panelOpen })
        AnimatedVisibility(
            visible = panelOpen,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(spring(0.82f, 420f)) { it },
            exit = slideOutVertically(spring(1f, 700f)) { it },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .onSizeChanged { panelHeight = it.height }
                    .background(KineticColors.Raised)
                    .drawWithContent {
                        drawContent()
                        drawLine(KineticColors.Edge, Offset.Zero, Offset(size.width, 0f), KineticSpacing.Hairline.toPx())
                    }
                    .navigationBarsPadding()
                    .padding(start = KineticSpacing.Gutter, end = KineticSpacing.Gutter, bottom = KineticSpacing.L),
            ) {
                KineticTabs(LessonTab.entries, tab, { it.label }, { tab = it })
                Spacer(Modifier.height(KineticSpacing.Xl))
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                        (fadeIn(tween(140, 60)) + slideInHorizontally(spring(0.82f, 600f)) { direction * it / 6 }) togetherWith
                            (fadeOut(tween(90)) + slideOutHorizontally { -direction * it / 6 }) using
                            SizeTransform(clip = false)
                    },
                    label = "lessonTab",
                ) { current ->
                    when (current) {
                        LessonTab.Tune -> TunePanel(
                            style = style,
                            onStyle = { style = it },
                            onCommit = { replayKey++ },
                        )
                        LessonTab.Anatomy -> AnatomyNotes(style, settleMillis)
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

@Composable
private fun TopBar(panelOpen: Boolean, onBack: () -> Unit, onBundle: () -> Unit, onTogglePanel: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(KineticColors.Ink)
            .drawWithContent {
                drawContent()
                val line = KineticSpacing.Hairline.toPx()
                drawLine(KineticColors.Line, Offset(0f, size.height - line), Offset(size.width, size.height - line), line)
            }
            .statusBarsPadding()
            .padding(horizontal = KineticSpacing.Gutter, vertical = KineticSpacing.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KineticIconButton(onClick = onBack, contentDescription = "Back", size = 56.dp) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = KineticColors.Paper)
        }
        KineticIconButton(onClick = onBundle, contentDescription = "Get the bundle", size = 48.dp) {
            Icon(Icons.Rounded.Share, null, tint = KineticColors.Paper)
        }
        Spacer(Modifier.width(KineticSpacing.M))
        KineticScramble("03", style = KineticType.Meta.copy(color = KineticColors.Accent), modifier = Modifier.weight(1f))
        KineticButton(
            text = if (panelOpen) "Close" else "Take it apart",
            onClick = onTogglePanel,
            icon = if (panelOpen) Icons.Rounded.Close else Icons.Rounded.Settings,
            fill = if (panelOpen) KineticColors.Paper else KineticColors.Accent,
        )
    }
}

@Composable
private fun TunePanel(style: KineticStyle, onStyle: (KineticStyle) -> Unit, onCommit: () -> Unit) {
    val house = KineticStyle.Default
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.Xs)) {
        KineticSlider(
            "Stagger", "${style.letterStaggerMillis.roundToInt()} ms / letter", style.letterStaggerMillis, 0f..120f,
            { onStyle(style.copy(letterStaggerMillis = it)) }, default = house.letterStaggerMillis, onValueChangeFinished = onCommit,
        )
        KineticSlider(
            "Rise", "${(style.rise * 100).roundToInt()}% of line", style.rise, 0f..1.6f,
            { onStyle(style.copy(rise = it)) }, default = house.rise, onValueChangeFinished = onCommit,
        )
        KineticSlider(
            "Tracking", "%+.1f sp".format(style.tracking), style.tracking, -8f..6f,
            { onStyle(style.copy(tracking = it)) }, default = house.tracking, onValueChangeFinished = onCommit,
        )
        KineticSlider(
            "Emphasis", "%.2f×".format(style.emphasisScale), style.emphasisScale, 1f..1.4f,
            { onStyle(style.copy(emphasisScale = it)) }, default = house.emphasisScale, onValueChangeFinished = onCommit,
        )
        KineticSlider(
            "Damping", "ζ %.2f".format(style.damping), style.damping, 0.2f..1f,
            { onStyle(style.copy(damping = it)) }, default = house.damping, onValueChangeFinished = onCommit,
        )
        KineticSlider(
            "Fade", "${(style.fade * 100).roundToInt()}%", style.fade, 0f..1f,
            { onStyle(style.copy(fade = it)) }, default = house.fade, onValueChangeFinished = onCommit,
        )
        Spacer(Modifier.height(KineticSpacing.S))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = insight(style),
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(90)) },
                modifier = Modifier.weight(1f),
                label = "insight",
            ) { text ->
                BasicText(text, style = KineticType.Body.copy(fontSize = KineticType.Label.fontSize, lineHeight = KineticType.Label.lineHeight))
            }
            Spacer(Modifier.width(KineticSpacing.M))
            KineticButton(
                "Reset",
                onClick = {
                    onStyle(KineticStyle.Default)
                    onCommit()
                },
                icon = Icons.Rounded.Refresh,
                fill = KineticColors.Paper,
            )
        }
    }
}

/** What the current recipe teaches, in one line. The fade slider is the trap. */
private fun insight(style: KineticStyle): String = when {
    style.fade > 0.05f -> "Fading in? Letters go ghostly and drift over their neighbours. Mask them."
    style.letterStaggerMillis > 70f -> "Too slow: the reader waits on the headline."
    style.letterStaggerMillis < 8f -> "No stagger: it lands as a block, not as words."
    style.rise < 0.35f -> "Barely any rise: letters blink on instead of arriving."
    style.damping < 0.5f -> "Bouncy letters wobble, and wobbling type is hard to read."
    style.tracking > 0f -> "Loose tracking: big type falls apart. Set it tight."
    style.tracking < -6f -> "Letters collide. Tight, never touching."
    style.emphasisScale > 1.2f -> "Emphasis that big shouts. Step up, don't jump."
    style.rise > 1.25f -> "Over-travel: letters appear late, then rush."
    style == KineticStyle.Default -> "The house recipe: masked, quick, tight."
    else -> "Still kinetic. Tap Reset to compare."
}

@Composable
private fun AnatomyNotes(style: KineticStyle, settleMillis: Long) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Note("1", "Mask", "each line clips its own letters")
        Note("2", "Order", "reading order, spaces skipped")
        Note("3", "Stagger", "${style.letterStaggerMillis.roundToInt()} ms × letter index")
        Note("4", "Rise", "${(style.rise * 100).roundToInt()}% of the line height")
        Note("5", "Spring", "ζ ${"%.2f".format(style.damping)} · k ${KineticMotion.RiseStiffness.roundToInt()} · $settleMillis ms")
        Spacer(Modifier.height(KineticSpacing.Xs))
        BasicText(
            "One clock drives the word and the chart. Tap the timeline to run it again.",
            style = KineticType.Body.copy(fontSize = KineticType.Label.fontSize, lineHeight = KineticType.Label.lineHeight),
        )
    }
}

@Composable
private fun Note(number: String, name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicText(number, style = KineticType.Meta.copy(color = KineticColors.Accent), modifier = Modifier.width(22.dp))
        BasicText(name.uppercase(), style = KineticType.Meta.copy(color = KineticColors.Paper), modifier = Modifier.width(88.dp))
        BasicText(detail, style = KineticType.Meta.copy(letterSpacing = KineticType.Meta.letterSpacing * 0.5f), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MotionPanel(
    style: KineticStyle,
    speed: Float,
    onSpeed: (Float) -> Unit,
    settleMillis: Int,
    playhead: () -> Float?,
    onReplay: () -> Unit,
) {
    Column {
        BasicText("SPEED", style = KineticType.Meta)
        Spacer(Modifier.height(KineticSpacing.S))
        Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.S)) {
            LessonSpeeds.forEach { option ->
                KineticTag(speedLabel(option), selected = speed == option, onClick = { onSpeed(option) })
            }
        }
        Spacer(Modifier.height(KineticSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText("RISE SPRING", style = KineticType.Meta.copy(color = KineticColors.Paper), modifier = Modifier.weight(1f))
            BasicText("ζ ${"%.2f".format(style.damping)} · k ${KineticMotion.RiseStiffness.roundToInt()}", style = KineticType.Meta)
        }
        Spacer(Modifier.height(KineticSpacing.S))
        Box(Modifier.fillMaxWidth().border(KineticSpacing.Hairline, KineticColors.Edge)) {
            MotionCurve(
                spec = spring(style.damping, KineticMotion.RiseStiffness),
                playhead = playhead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .padding(KineticSpacing.S),
                lineColor = KineticColors.Paper,
                guideColor = KineticColors.Edge,
                accent = KineticColors.Accent,
            )
        }
        Spacer(Modifier.height(KineticSpacing.S))
        val stagger = style.letterStaggerMillis / speed
        val lands = ((HeadlineLetters - 1) * style.letterStaggerMillis / speed + settleMillis).roundToInt()
        BasicText(
            "Each letter settles in $settleMillis ms, ${stagger.roundToInt()} ms after the one before. The $HeadlineLetters-letter headline lands in $lands ms.",
            style = KineticType.Body.copy(fontSize = KineticType.Meta.fontSize, lineHeight = KineticType.Meta.lineHeight, color = KineticColors.Muted),
        )
        Spacer(Modifier.height(KineticSpacing.L))
        KineticButton("Replay entrance", onClick = onReplay, icon = Icons.Rounded.Refresh, modifier = Modifier.fillMaxWidth())
    }
}
