package com.easit.special.playground

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.easit.special.core.lesson.LessonSpeeds
import com.easit.special.core.lesson.speedLabel
import com.easit.special.core.motion.motionSpring
import com.easit.special.core.motion.motionTween

/** A hairline-bordered panel: the lab's only container. */
@Composable
fun LabPanel(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(LabSpacing.L), content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(LabShapes.Panel)
            .background(LabColors.Panel)
            .border(LabSpacing.Hairline, LabColors.Hairline, LabShapes.Panel)
            .padding(padding),
        content = content,
    )
}

/** Small uppercase label above a group of controls, with an optional value on the right. */
@Composable
fun LabSectionTitle(text: String, modifier: Modifier = Modifier, value: String? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(), style = LabType.Caption, modifier = Modifier.weight(1f))
        if (value != null) Text(value, style = LabType.Mono.copy(color = LabColors.Accent))
    }
}

/**
 * The lab's one control shape: a hairline pill inside a full 48 dp touch target.
 * Selected fills with a quiet accent. Pressing gives a small, quick squeeze.
 */
@Composable
fun LabChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    mono: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val squeeze by animateFloatAsState(if (pressed) 0.96f else 1f, motionSpring(0.7f, 1200f), label = "press")
    val fill by animateColorAsState(if (selected) LabColors.AccentQuiet else LabColors.Base.copy(alpha = 0f), motionTween(160), label = "fill")
    val edge by animateColorAsState(if (selected) LabColors.Accent.copy(alpha = 0.7f) else LabColors.HairlineStrong, motionTween(160), label = "edge")
    val ink = if (selected) LabColors.Accent else LabColors.ContentPrimary
    Box(
        modifier
            .heightIn(min = LabSpacing.Touch)
            .semantics { this.selected = selected }
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .graphicsLayer {
                    scaleX = squeeze
                    scaleY = squeeze
                }
                .heightIn(min = 36.dp)
                .clip(LabShapes.Control)
                .background(fill)
                .border(LabSpacing.Hairline, edge, LabShapes.Control)
                .padding(horizontal = LabSpacing.M),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = (if (mono) LabType.Mono else LabType.Label).copy(color = ink), maxLines = 1)
        }
    }
}

/** A slider with a hairline track and a round accent thumb; its label and value sit above it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabSlider(
    label: String,
    value: String,
    position: Float,
    onPosition: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    onFinished: (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(modifier.fillMaxWidth()) {
        LabSectionTitle(label, value = value)
        Slider(
            value = position,
            onValueChange = onPosition,
            valueRange = range,
            onValueChangeFinished = onFinished,
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth().heightIn(min = LabSpacing.Touch),
            thumb = {
                Box(
                    Modifier
                        .size(20.dp)
                        .background(LabColors.Base, CircleShape)
                        .border(2.dp, LabColors.Accent, CircleShape)
                        .padding(5.dp)
                        .background(LabColors.Accent, CircleShape),
                )
            },
            track = { state ->
                Canvas(Modifier.fillMaxWidth().height(20.dp)) {
                    val span = state.valueRange.endInclusive - state.valueRange.start
                    val fraction = if (span == 0f) 0f else ((state.value - state.valueRange.start) / span).coerceIn(0f, 1f)
                    val y = size.height / 2
                    drawLine(LabColors.HairlineStrong, Offset(0f, y), Offset(size.width, y), 2.dp.toPx(), StrokeCap.Round)
                    drawLine(LabColors.Accent, Offset(0f, y), Offset(size.width * fraction, y), 2.dp.toPx(), StrokeCap.Round)
                }
            },
        )
    }
}

/** A labelled number under a curve. [compare] shows the pinned spring's value beneath it. */
@Composable
fun Readout(label: String, value: String, modifier: Modifier = Modifier, compare: String? = null) {
    Column(modifier) {
        Text(label.uppercase(), style = LabType.Caption, maxLines = 1)
        Spacer(Modifier.height(LabSpacing.Xs))
        Text(value, style = LabType.Readout, maxLines = 1)
        if (compare != null) Text(compare, style = LabType.Mono.copy(color = LabColors.Compare), maxLines = 1)
    }
}

/** Equal-width text tabs over a hairline, with an accent underline that springs between them. */
@Composable
fun <T> LabTabs(tabs: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val index by animateFloatAsState(tabs.indexOf(selected).toFloat(), motionSpring(0.8f, 500f), label = "tab")
    Row(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val line = LabSpacing.Hairline.toPx()
                drawLine(LabColors.Hairline, Offset(0f, size.height - line / 2), Offset(size.width, size.height - line / 2), line)
                val cell = size.width / tabs.size
                val inset = cell * 0.22f
                val y = size.height - 1.dp.toPx()
                drawLine(
                    LabColors.Accent,
                    Offset(cell * index + inset, y),
                    Offset(cell * (index + 1) - inset, y),
                    2.dp.toPx(),
                    StrokeCap.Round,
                )
            },
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(LabSpacing.Touch)
                    .semantics { this.selected = isSelected }
                    .clickable(role = Role.Tab) { onSelect(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(tab),
                    style = LabType.Label.copy(color = if (isSelected) LabColors.ContentPrimary else LabColors.ContentTertiary),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Slow-motion choices for the preview. */
@Composable
fun SpeedRow(speed: Float, onSpeed: (Float) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("SPEED", style = LabType.Caption, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LessonSpeeds.forEach { option ->
                LabChip(
                    text = speedLabel(option),
                    selected = speed == option,
                    onClick = { onSpeed(option) },
                    mono = true,
                    modifier = Modifier.widthIn(min = 52.dp),
                )
            }
        }
    }
}

/**
 * Presets laid out one row per group (style), each row scrolling sideways if it
 * runs out of room, so nineteen springs stay scannable on a phone.
 */
@Composable
fun <T> PresetRows(
    presets: List<T>,
    group: (T) -> String,
    name: (T) -> String,
    isSelected: (T) -> Boolean,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        presets.groupedInOrder(group).forEach { (title, items) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = LabType.Body, modifier = Modifier.width(72.dp), maxLines = 1)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items.forEach { item ->
                        LabChip(name(item), selected = isSelected(item), onClick = { onSelect(item) })
                    }
                }
            }
        }
    }
}
