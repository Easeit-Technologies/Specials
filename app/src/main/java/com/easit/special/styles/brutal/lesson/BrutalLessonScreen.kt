package com.easit.special.styles.brutal.lesson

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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.LessonTab
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.sample
import com.easit.special.styles.brutal.BrutalButton
import com.easit.special.styles.brutal.BrutalChip
import com.easit.special.styles.brutal.BrutalColors
import com.easit.special.styles.brutal.BrutalIconButton
import com.easit.special.styles.brutal.BrutalMotion
import com.easit.special.styles.brutal.BrutalPaper
import com.easit.special.styles.brutal.BrutalShowcase
import com.easit.special.styles.brutal.BrutalSpacing
import com.easit.special.styles.brutal.BrutalStyle
import com.easit.special.styles.brutal.BrutalSurface
import com.easit.special.styles.brutal.BrutalType
import com.easit.special.styles.brutal.LocalBrutalStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Neo-brutalism, taught: the live planner, plus a panel to tune the recipe (including
 * a trap), see a block's spec drawn in redline, and slow the slap-down motion.
 */
@Composable
fun BrutalLessonScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onBundle: () -> Unit = {}) {
    var style by remember { mutableStateOf(BrutalStyle.Default) }
    var speed by remember { mutableFloatStateOf(1f) }
    var tab by remember { mutableStateOf(LessonTab.Tune) }
    var panelOpen by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }

    val entrance = remember { spring<Float>(BrutalMotion.DropDamping, BrutalMotion.DropStiffness) }
    val settleMillis = remember(entrance) { entrance.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 84.dp
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier.fillMaxSize()) {
        BrutalPaper()
        CompositionLocalProvider(LocalBrutalStyle provides style, LocalMotionScale provides 1f / speed) {
            AnimatedContent(
                targetState = panelOpen && tab == LessonTab.Anatomy,
                transitionSpec = { fadeIn(tween(250, 100)) togetherWith fadeOut(tween(150)) },
                label = "stage",
            ) { redline ->
                if (redline) {
                    BrutalRedlineView(style, Modifier.padding(top = topInset, bottom = bottomInset + 250.dp))
                } else {
                    BrutalShowcase(replayKey = replayKey, contentPadding = PaddingValues(top = topInset))
                }
            }
        }

        // The lesson's own chrome keeps the house recipe whatever the learner tunes.
        CompositionLocalProvider(LocalBrutalStyle provides BrutalStyle.Default) {
            TopBar(panelOpen, onBack, onBundle = onBundle, onTogglePanel = { panelOpen = !panelOpen })
            AnimatedVisibility(
                visible = panelOpen,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(spring(0.6f, 500f)) { it } + fadeIn(tween(80)),
                exit = slideOutVertically(spring(1f, 900f)) { it },
            ) {
                BrutalSurface(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = BrutalSpacing.M, end = BrutalSpacing.M + 6.dp, bottom = BrutalSpacing.M + 6.dp),
                ) {
                    Column(Modifier.padding(BrutalSpacing.Xl)) {
                        BrutalSegments(LessonTab.entries, tab, { it.label }, { tab = it })
                        Spacer(Modifier.height(BrutalSpacing.Xl))
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                (fadeIn(tween(120, 60)) + slideInHorizontally(spring(0.6f, 700f)) { direction * it / 4 }) togetherWith
                                    (fadeOut(tween(90)) + slideOutHorizontally { -direction * it / 4 }) using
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

@Composable
private fun TopBar(panelOpen: Boolean, onBack: () -> Unit, onBundle: () -> Unit, onTogglePanel: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(BrutalColors.Paper)
            .drawWithContent {
                drawContent()
                drawLine(BrutalColors.Ink, Offset(0f, size.height), Offset(size.width, size.height), 3.dp.toPx())
            }
            .statusBarsPadding()
            .padding(start = BrutalSpacing.Gutter, end = BrutalSpacing.Gutter, top = BrutalSpacing.M, bottom = BrutalSpacing.L),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrutalIconButton(onClick = onBack, contentDescription = "Back") {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = BrutalColors.Ink)
        }
        BrutalIconButton(onClick = onBundle, contentDescription = "Get the bundle") {
            Icon(Icons.Rounded.Share, null, tint = BrutalColors.Ink)
        }
        Spacer(Modifier.weight(1f))
        BrutalButton(
            text = if (panelOpen) "Close" else "Take it apart",
            onClick = onTogglePanel,
            icon = if (panelOpen) Icons.Rounded.Close else Icons.Rounded.Settings,
            fill = if (panelOpen) BrutalColors.White else BrutalColors.Yellow,
        )
    }
}

@Composable
private fun TunePanel(style: BrutalStyle, onStyle: (BrutalStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BrutalSpacing.Xs)) {
        BrutalSlider("Border", "${"%.1f".format(style.border.value)} dp", style.border.value, 0f..6f, {
            onStyle(style.copy(border = it.dp))
        })
        BrutalSlider("Shadow offset", "${style.shadow.value.roundToInt()} dp", style.shadow.value, 0f..14f, {
            onStyle(style.copy(shadow = it.dp))
        })
        BrutalSlider("Corners", "${style.radius.value.roundToInt()} dp", style.radius.value, 0f..32f, {
            onStyle(style.copy(radius = it.dp))
        })
        BrutalSlider("Shadow blur", "${style.shadowBlur.value.roundToInt()} dp", style.shadowBlur.value, 0f..24f, {
            onStyle(style.copy(shadowBlur = it.dp))
        })
        BrutalSlider("Tilt", "${"%.1f".format(style.tilt)}°", style.tilt, 0f..10f, {
            onStyle(style.copy(tilt = it))
        })
        Spacer(Modifier.height(BrutalSpacing.S))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = insight(style),
                transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(80)) },
                modifier = Modifier.weight(1f),
                label = "insight",
            ) { text ->
                Text(text, style = BrutalType.Body.copy(fontSize = BrutalType.Label.fontSize, lineHeight = BrutalType.Label.lineHeight))
            }
            Spacer(Modifier.padding(start = BrutalSpacing.M))
            BrutalButton("Reset", onClick = { onStyle(BrutalStyle.Default) }, icon = Icons.Rounded.Refresh, fill = BrutalColors.White)
        }
    }
}

/** What the current recipe teaches, in one line. The blur slider is the trap. */
private fun insight(style: BrutalStyle): String = when {
    style.shadowBlur.value > 1.5f -> "Soft shadow? That's Material. Brutal shadows are hard."
    style.border.value < 1.5f -> "No outline: this is just flat design now."
    style.shadow.value < 2f -> "No offset: blocks lose their weight and float."
    style.radius.value > 22f -> "Too round: this is drifting into claymorphism."
    style.shadow.value > 10f -> "A huge offset reads as a glitch, not depth."
    style.tilt > 7f -> "Too much tilt: playful turns into broken."
    style == BrutalStyle.Default -> "The house recipe: loud, flat, heavy."
    else -> "Still brutal. Tap Reset to compare."
}

@Composable
private fun AnatomyNotes(style: BrutalStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Note("1", "Radius", "${style.radius.value.roundToInt()} dp on every box, pills for tags")
        Note("2", "Border", "${"%.1f".format(style.border.value)} dp solid ink, everywhere")
        Note("3", "Shadow", "${style.shadow.value.roundToInt()} dp down-right, zero blur")
        Note("4", "Padding", "${BrutalSpacing.CardPadding.value.roundToInt()} dp inside cards")
        Note("5", "Type", "Black weight for numbers and titles")
        Spacer(Modifier.height(BrutalSpacing.Xs))
        Text("Everything is a spec you can measure. Nothing is \"about\".", style = BrutalType.Body.copy(fontSize = BrutalType.Label.fontSize))
    }
}

@Composable
private fun Note(number: String, name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, style = BrutalType.Mono.copy(color = BrutalColors.Redline), modifier = Modifier.padding(end = 10.dp))
        Text(name.uppercase(), style = BrutalType.Mono, modifier = Modifier.weight(0.4f))
        Text(detail, style = BrutalType.Body.copy(fontSize = BrutalType.Mono.fontSize), modifier = Modifier.weight(1f))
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
        Text("SPEED", style = BrutalType.Mono)
        Spacer(Modifier.height(BrutalSpacing.S))
        Row(horizontalArrangement = Arrangement.spacedBy(BrutalSpacing.S)) {
            LessonSpeeds.forEach { option ->
                BrutalChip(speedLabel(option), selected = speed == option, onClick = { onSpeed(option) })
            }
        }
        Spacer(Modifier.height(BrutalSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("DROP SPRING", style = BrutalType.Mono, modifier = Modifier.weight(1f))
            Text(
                "ζ ${BrutalMotion.DropDamping} · k ${BrutalMotion.DropStiffness.roundToInt()}",
                style = BrutalType.Mono,
            )
        }
        Spacer(Modifier.height(BrutalSpacing.S))
        BrutalSurface(Modifier.fillMaxWidth()) {
            MotionCurve(
                spec = spring(BrutalMotion.DropDamping, BrutalMotion.DropStiffness),
                playhead = playhead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .padding(BrutalSpacing.S),
                lineColor = BrutalColors.Ink,
                guideColor = BrutalColors.Ink.copy(alpha = 0.3f),
                accent = BrutalColors.Pink,
            )
        }
        Spacer(Modifier.height(BrutalSpacing.S))
        Text(
            "Overshoots on purpose. Settles in $settleMillis ms, ${(BrutalMotion.StaggerMillis / speed).roundToInt()} ms between blocks.",
            style = BrutalType.Body.copy(fontSize = BrutalType.Mono.fontSize, lineHeight = BrutalType.Mono.lineHeight),
        )
        Spacer(Modifier.height(BrutalSpacing.L))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BrutalButton("Replay entrance", onClick = onReplay, icon = Icons.Rounded.Refresh, fill = BrutalColors.Pink)
        }
    }
}
