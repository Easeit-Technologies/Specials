package com.easit.special.styles.shader.lesson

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.LessonTab
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.sample
import com.easit.special.styles.shader.LocalShaderStyle
import com.easit.special.styles.shader.ShaderButton
import com.easit.special.styles.shader.ShaderChip
import com.easit.special.styles.shader.ShaderColors
import com.easit.special.styles.shader.ShaderIconButton
import com.easit.special.styles.shader.ShaderMotion
import com.easit.special.styles.shader.ShaderPanel
import com.easit.special.styles.shader.ShaderScene
import com.easit.special.styles.shader.ShaderShapes
import com.easit.special.styles.shader.ShaderShowcase
import com.easit.special.styles.shader.ShaderSpacing
import com.easit.special.styles.shader.ShaderStyle
import com.easit.special.styles.shader.ShaderType
import com.easit.special.styles.shader.agslAvailable
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Aurora shaders, taught: the live membership screen, plus a panel to tune the
 * shader uniforms (including traps), take the pipeline apart stage by stage, and
 * slow everything down, shader time included.
 */
@Composable
fun ShaderLessonScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onBundle: () -> Unit = {}) {
    var style by remember { mutableStateOf(ShaderStyle.Default) }
    var speed by remember { mutableFloatStateOf(1f) }
    var tab by remember { mutableStateOf(LessonTab.Tune) }
    var panelOpen by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }

    val entrance = remember { spring<Float>(ShaderMotion.EmergeDamping, ShaderMotion.EmergeStiffness) }
    val settleMillis = remember(entrance) { entrance.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 80.dp
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    CompositionLocalProvider(LocalShaderStyle provides style, LocalMotionScale provides 1f / speed) {
        ShaderScene(modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = panelOpen && tab == LessonTab.Anatomy,
                transitionSpec = { fadeIn(tween(420, 120)) togetherWith fadeOut(tween(200)) },
                label = "stage",
            ) { anatomy ->
                if (anatomy) {
                    ShaderPipelineView(Modifier.padding(top = topInset, bottom = bottomInset + 360.dp))
                } else {
                    ShaderShowcase(replayKey = replayKey, contentPadding = PaddingValues(top = topInset))
                }
            }

            // The lesson's own chrome keeps the house recipe (and real time), whatever the
            // learner tunes. Only the renderer choice carries over, so the comparison is honest.
            CompositionLocalProvider(
                LocalMotionScale provides 1f,
                LocalShaderStyle provides ShaderStyle.Default.copy(forceFallback = style.forceFallback),
            ) {
                TopBar(panelOpen, onBack, onBundle = onBundle, onTogglePanel = { panelOpen = !panelOpen })
                AnimatedVisibility(
                    visible = panelOpen,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically(spring(0.82f, 320f)) { it } + fadeIn(),
                    exit = slideOutVertically(spring(1f, 600f)) { it } + fadeOut(),
                ) {
                    ShaderPanel(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(ShaderSpacing.M),
                        fill = ShaderColors.Deep.copy(alpha = 0.94f),
                    ) {
                        Column(Modifier.padding(ShaderSpacing.Xl)) {
                            ShaderSegments(LessonTab.entries, tab, { it.label }, { tab = it })
                            Spacer(Modifier.height(ShaderSpacing.L))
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
                                    LessonTab.Anatomy -> AnatomyNotes(style, onStyle = { style = it })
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
            .padding(horizontal = ShaderSpacing.Gutter, vertical = ShaderSpacing.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShaderIconButton(onClick = onBack, contentDescription = "Back") {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = ShaderColors.ContentPrimary)
        }
        ShaderIconButton(onClick = onBundle, contentDescription = "Get the bundle") {
            Icon(Icons.Rounded.Share, null, tint = ShaderColors.ContentPrimary)
        }
        Spacer(Modifier.weight(1f))
        ShaderButton(
            text = if (panelOpen) "Close" else "Take it apart",
            onClick = onTogglePanel,
            icon = if (panelOpen) Icons.Rounded.Close else Icons.Rounded.Settings,
            prominent = false,
        )
    }
}

@Composable
private fun TunePanel(style: ShaderStyle, onStyle: (ShaderStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ShaderSlider("Flow speed", "%.2f/s".format(style.flow), style.flow, 0f..0.4f, {
            onStyle(style.copy(flow = it))
        }, warn = style.flow > FlowTrap)
        ShaderSlider("Noise scale", "%.1f".format(style.scale), style.scale, 0.5f..4.5f, {
            onStyle(style.copy(scale = it))
        }, warn = style.scale > ScaleTrap)
        ShaderSlider("Warp", "%.1f".format(style.warp), style.warp, 0f..4f, {
            onStyle(style.copy(warp = it))
        }, warn = style.warp > WarpTrap)
        ShaderSlider("Grain", "${(style.grain * 100).roundToInt()}%", style.grain, 0f..0.3f, {
            onStyle(style.copy(grain = it))
        }, warn = style.grain > GrainTrap)
        ShaderSlider("Hue shift", "${if (style.hueShift < 0) "−" else "+"}${abs(style.hueShift).roundToInt()}°", style.hueShift, -180f..180f, {
            onStyle(style.copy(hueShift = it))
        })
        ShaderSlider("Veil", "${(style.veil * 100).roundToInt()}%", style.veil, 0f..0.9f, {
            onStyle(style.copy(veil = it))
        }, warn = style.veil < VeilTrap)
        Spacer(Modifier.height(ShaderSpacing.S))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = insight(style),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                modifier = Modifier.weight(1f),
                label = "insight",
            ) { text ->
                Text(text, style = ShaderType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp, color = ShaderColors.ContentPrimary))
            }
            Spacer(Modifier.width(ShaderSpacing.M))
            ShaderButton("Reset", onClick = { onStyle(ShaderStyle.Default.copy(forceFallback = style.forceFallback)) }, icon = Icons.Rounded.Refresh, prominent = false)
        }
    }
}

private const val FlowTrap = 0.24f
private const val ScaleTrap = 3.4f
private const val WarpTrap = 2.6f
private const val GrainTrap = 0.16f
private const val VeilTrap = 0.45f

/** What the current uniforms teach, in one line. The veil slider is the trap. */
private fun insight(style: ShaderStyle): String = when {
    style.veil < VeilTrap -> "No veil: bright aurora slides under the text and contrast fails."
    style.grain > GrainTrap -> "That's static, not film. Grain should be felt, not seen."
    style.warp > WarpTrap -> "Over-warped: silk turns to noise soup. Nothing reads calm."
    style.flow > FlowTrap -> "Too fast: the backdrop fights the content for attention."
    style.scale > ScaleTrap -> "Cells too small: it reads as camouflage, not light."
    style.flow < 0.01f -> "Frozen. Right for reduced motion; otherwise it's just a gradient."
    style.warp < 0.3f -> "No warp: plain noise looks like smoke, not aurora."
    style.grain < 0.02f -> "No grain: dark gradients band into visible steps."
    style == ShaderStyle.Default.copy(forceFallback = style.forceFallback) -> "The house recipe: slow, dark, luminous, and every line legible."
    else -> "Still aurora. Tap Reset to compare."
}

@Composable
private fun AnatomyNotes(style: ShaderStyle, onStyle: (ShaderStyle) -> Unit) {
    val agsl = agslAvailable() && !style.forceFallback
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(ShaderSpacing.S)) {
            ShaderChip(
                "AGSL",
                selected = agsl,
                onClick = { if (agslAvailable()) onStyle(style.copy(forceFallback = false)) },
                modifier = Modifier.weight(1f),
            )
            ShaderChip(
                "Android 12 fallback",
                selected = !agsl,
                onClick = { onStyle(style.copy(forceFallback = true)) },
                modifier = Modifier.weight(1.6f),
            )
        }
        Spacer(Modifier.height(ShaderSpacing.M))
        val notes = if (agsl) AgslNotes else FallbackNotes
        notes.forEachIndexed { i, (name, detail) ->
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}", style = ShaderType.Mono.copy(color = LocalShaderStyle.current.palette[0]), modifier = Modifier.width(22.dp))
                Text(name.uppercase(), style = ShaderType.Caption.copy(color = ShaderColors.ContentPrimary), modifier = Modifier.width(88.dp))
                Text(detail(style), style = ShaderType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp), modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(ShaderSpacing.S))
        Text(
            if (agsl) {
                "One program, stopped early by its stage uniform. Tap the stack to run it again."
            } else if (agslAvailable()) {
                "What Android 12 devices see. Same palette and motion, drawn with gradients."
            } else {
                "This device can't run AGSL (it needs API 33), so you're seeing the fallback."
            },
            style = ShaderType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp, color = ShaderColors.ContentTertiary),
        )
    }
}

private val AgslNotes: List<Pair<String, (ShaderStyle) -> String>> = listOf(
    "Noise" to { s -> "4-octave fbm at scale ${"%.1f".format(s.scale)}" },
    "Warp" to { s -> "2 more fbm push it by ${"%.1f".format(s.warp)}" },
    "Map" to { _ -> "field → 4 hues, ridges glow" },
    "Grain" to { s -> "${ShaderMotion.GrainFps} fps · ${(s.grain * 100).roundToInt()}%" },
    "Composite" to { s -> "half-res field · veil ${(s.veil * 100).roundToInt()}%" },
)

private val FallbackNotes: List<Pair<String, (ShaderStyle) -> String>> = listOf(
    "Blobs" to { _ -> "4 radial gradients on orbits" },
    "Blend" to { _ -> "screen, so overlaps glow" },
    "Grain" to { s -> "bitmap tile · ${(s.grain * 100).roundToInt()}%" },
    "Composite" to { s -> "veil ${(s.veil * 100).roundToInt()}% · rings for ripples" },
)

@Composable
private fun MotionPanel(
    speed: Float,
    onSpeed: (Float) -> Unit,
    settleMillis: Int,
    playhead: () -> Float?,
    onReplay: () -> Unit,
) {
    val palette = LocalShaderStyle.current.palette
    Column {
        Text("SPEED", style = ShaderType.Caption.copy(color = ShaderColors.ContentSecondary))
        Spacer(Modifier.height(ShaderSpacing.S))
        Row(horizontalArrangement = Arrangement.spacedBy(ShaderSpacing.S)) {
            LessonSpeeds.forEach { option ->
                ShaderChip(speedLabel(option), selected = speed == option, onClick = { onSpeed(option) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(ShaderSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("EMERGE SPRING", style = ShaderType.Caption.copy(color = ShaderColors.ContentSecondary), modifier = Modifier.weight(1f))
            Text(
                "ζ ${ShaderMotion.EmergeDamping} · k ${ShaderMotion.EmergeStiffness.roundToInt()}",
                style = ShaderType.Mono.copy(fontSize = ShaderType.Caption.fontSize),
            )
        }
        Spacer(Modifier.height(ShaderSpacing.S))
        ShaderPanel(Modifier.fillMaxWidth(), shape = ShaderShapes.Inner) {
            MotionCurve(
                spec = spring(ShaderMotion.EmergeDamping, ShaderMotion.EmergeStiffness),
                playhead = playhead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .padding(ShaderSpacing.S),
                lineColor = ShaderColors.ContentPrimary,
                guideColor = ShaderColors.ContentPrimary.copy(alpha = 0.22f),
                accent = palette[0],
            )
        }
        Spacer(Modifier.height(ShaderSpacing.S))
        Text(
            "Settles in $settleMillis ms, ${(ShaderMotion.StaggerMillis / speed).roundToInt()} ms apart. " +
                "Shader time slows with it: flow, grain, shimmer and foil all run at ${speedLabel(speed)}.",
            style = ShaderType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp),
        )
        Spacer(Modifier.height(ShaderSpacing.L))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ShaderButton("Replay entrance", onClick = onReplay, icon = Icons.Rounded.Refresh, prominent = false)
        }
    }
}
