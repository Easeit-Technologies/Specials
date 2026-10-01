package com.easit.special.playground

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring as composeSpring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.LocalMotionScale
import com.easit.special.core.motion.MotionCurve
import com.easit.special.core.motion.motionSpring
import com.easit.special.core.motion.motionTween
import com.easit.special.core.motion.sample
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Spring tab: a puck that springs on tap with its strobe trail, the spring's curve,
 * its read-outs, damping and stiffness sliders, every style's named springs, and a
 * pin to compare the current spring against a second one.
 */
@Composable
fun SpringTab(
    spring: SpringParams,
    onSpring: (SpringParams) -> Unit,
    pinned: SpringParams?,
    onPinned: (SpringParams?) -> Unit,
    speed: Float,
    onSpeed: (Float) -> Unit,
) {
    // The curve is plotted in real time; only the preview and playhead slow down.
    val curve = remember(spring) { composeSpring<Float>(spring.dampingRatio, spring.stiffness) }
    val compareCurve = remember(pinned) { pinned?.let { composeSpring<Float>(it.dampingRatio, it.stiffness) } }
    val curveMillis = remember(curve) { curve.sample().durationMillis }
    val playhead = remember { Animatable(1f) }
    var playKey by remember { mutableIntStateOf(0) }

    Column {
        LabPanel(padding = PaddingValues(0.dp)) {
            CompositionLocalProvider(LocalMotionScale provides 1f / speed) {
                SpringPreview(
                    spring = spring,
                    pinned = pinned,
                    curveMillis = curveMillis,
                    playhead = playhead,
                    playKey = playKey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (pinned == null) 112.dp else 152.dp),
                )
            }
        }
        SpeedRow(speed, onSpeed, Modifier.padding(top = LabSpacing.Xs))
        Spacer(Modifier.height(LabSpacing.M))

        LabPanel {
            LabSectionTitle("Curve", value = "ζ ${formatFixed(spring.dampingRatio.toDouble(), 2)} · k ${spring.stiffness.roundToInt()}")
            Spacer(Modifier.height(LabSpacing.S))
            MotionCurve(
                spec = curve,
                playhead = { playhead.value },
                compare = compareCurve,
                lineColor = LabColors.Accent,
                guideColor = LabColors.HairlineStrong,
                accent = LabColors.Accent,
                compareColor = LabColors.Compare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp),
            )
            Spacer(Modifier.height(LabSpacing.M))
            Row {
                Readout("Overshoot", percent(spring.overshoot), Modifier.weight(1f), pinned?.let { percent(it.overshoot) })
                Readout("Settles", millis(spring.settleSeconds()), Modifier.weight(1f), pinned?.let { millis(it.settleSeconds()) })
                Readout("Response", seconds(spring.response), Modifier.weight(1f), pinned?.let { seconds(it.response) })
            }
            Spacer(Modifier.height(LabSpacing.S))
            Text(
                "Settles: within 1% of the target for good. Response: SwiftUI's name for the undamped period, 2π/√k.",
                style = LabType.Body,
            )
        }
        Spacer(Modifier.height(LabSpacing.M))

        LabPanel {
            LabSlider(
                label = "Damping ratio",
                value = formatFixed(spring.dampingRatio.toDouble(), 2),
                position = spring.dampingRatio,
                range = 0.1f..1f,
                onPosition = { onSpring(spring.copy(dampingRatio = (it * 100).roundToInt() / 100f)) },
            )
            Spacer(Modifier.height(LabSpacing.S))
            LabSlider(
                label = "Stiffness",
                value = spring.stiffness.roundToInt().toString(),
                position = stiffnessFraction(spring.stiffness),
                onPosition = { onSpring(spring.copy(stiffness = stiffnessAt(it).roundToInt().toFloat())) },
            )
            Spacer(Modifier.height(LabSpacing.S))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LabChip(
                    text = if (pinned == null) "Pin to compare" else "Unpin",
                    icon = if (pinned == null) Icons.Rounded.Add else Icons.Rounded.Close,
                    selected = pinned != null,
                    onClick = { onPinned(if (pinned == null) spring else null) },
                )
                Spacer(Modifier.weight(1f))
                Text(
                    pinned?.let { "dashed: ζ ${formatFixed(it.dampingRatio.toDouble(), 2)} · k ${it.stiffness.roundToInt()}" } ?: "",
                    style = LabType.Mono.copy(color = LabColors.Compare),
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(LabSpacing.M))

        LabPanel {
            LabSectionTitle("From the styles")
            Spacer(Modifier.height(LabSpacing.Xs))
            PresetRows(
                presets = SpringPresets,
                group = { it.group },
                name = { it.name },
                isSelected = { it.spring == spring },
                onSelect = {
                    onSpring(it.spring)
                    playKey++
                },
            )
        }
    }
}

/**
 * The puck. Tapping sends it to the other mark on the real spring (and the pinned
 * spring's puck alongside), restarts the playhead, and leaves a strobe trail.
 */
@Composable
private fun SpringPreview(
    spring: SpringParams,
    pinned: SpringParams?,
    curveMillis: Long,
    playhead: Animatable<Float, AnimationVector1D>,
    playKey: Int,
    modifier: Modifier,
) {
    val scope = rememberCoroutineScope()
    val puck = remember { Animatable(0f) }
    val other = remember { Animatable(0f) }
    val strobe = remember { Strobe() }
    var target by remember { mutableFloatStateOf(0f) }
    val scale = LocalMotionScale.current
    val spec = motionSpring<Float>(spring.dampingRatio, spring.stiffness)
    val compareSpec = pinned?.let { motionSpring<Float>(it.dampingRatio, it.stiffness) }
    val sweep = motionTween<Float>(curveMillis.toInt(), easing = LinearEasing)

    val play: () -> Unit = {
        target = 1f - target
        val to = target
        strobe.clear()
        scope.launch { puck.animateTo(to, spec) { strobe.record(value, System.nanoTime(), scale) } }
        if (compareSpec != null) scope.launch { other.animateTo(to, compareSpec) }
        scope.launch {
            playhead.snapTo(0f)
            playhead.animateTo(1f, sweep)
        }
    }
    // A newly pinned spring starts from wherever the puck rests.
    LaunchedEffect(pinned) { other.snapTo(target) }
    // Choosing a preset plays it straight away.
    LaunchedEffect(playKey) { if (playKey > 0) play() }

    Box(modifier.clickable(onClickLabel = "Play the spring", role = Role.Button, onClick = play)) {
        StrobeTrack(
            value = { puck.value },
            ghosts = strobe.ghosts,
            compare = if (pinned != null) ({ other.value }) else null,
            modifier = Modifier.fillMaxSize(),
        )
        Text("TAP TO SPRING", style = LabType.Caption, modifier = Modifier.padding(LabSpacing.M))
    }
}

private fun percent(fraction: Double) = formatFixed(fraction * 100, 1) + "%"

private fun millis(seconds: Double) = "${(seconds * 1000).roundToInt()} ms"

private fun seconds(seconds: Double) = formatFixed(seconds, 2) + " s"
