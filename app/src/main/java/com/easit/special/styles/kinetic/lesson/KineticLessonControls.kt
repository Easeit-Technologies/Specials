package com.easit.special.styles.kinetic.lesson

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.motionSpring
import com.easit.special.styles.kinetic.KineticColors
import com.easit.special.styles.kinetic.KineticEmphasis
import com.easit.special.styles.kinetic.KineticMotion
import com.easit.special.styles.kinetic.KineticSpacing
import com.easit.special.styles.kinetic.KineticType

/**
 * A slider drawn like a ruler: hairline track with quarter ticks, the value filled in
 * accent, a tall accent tick for the thumb, and a paper notch where the house value
 * sits ([default]), so there's always a way home.
 */
@Composable
fun KineticSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    default: Float? = null,
    onValueChangeFinished: () -> Unit = {},
) {
    val onChange by rememberUpdatedState(onValueChange)
    val onFinished by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(range)
    fun fractionOf(v: Float) = ((v - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    val fraction = fractionOf(value)
    val home = default?.let(::fractionOf)

    Column(modifier) {
        Row(Modifier.fillMaxWidth()) {
            BasicText(label.uppercase(), style = KineticType.Meta, modifier = Modifier.weight(1f))
            BasicText(valueText, style = KineticType.Meta.copy(color = KineticColors.Paper))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(30.dp)
                .semantics {
                    contentDescription = label
                    stateDescription = valueText
                    progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                    setProgress { target ->
                        onChange(target.coerceIn(range))
                        onFinished()
                        true
                    }
                }
                .pointerInput(Unit) {
                    val inset = 2.dp.toPx()
                    fun emit(x: Float) {
                        val f = ((x - inset) / (size.width - inset * 2)).coerceIn(0f, 1f)
                        val r = currentRange
                        onChange(r.start + f * (r.endInclusive - r.start))
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        emit(down.position.x)
                        drag(down.id) { change ->
                            emit(change.position.x)
                            change.consume()
                        }
                        onFinished()
                    }
                }
                .drawBehind {
                    val inset = 2.dp.toPx()
                    val line = 1.dp.toPx()
                    val y = size.height / 2
                    val width = size.width - inset * 2
                    val x = inset + width * fraction
                    drawLine(KineticColors.Edge, Offset(inset, y), Offset(inset + width, y), line)
                    for (q in 0..4) {
                        val tx = inset + width * q / 4
                        drawLine(KineticColors.Edge, Offset(tx, y - 4.dp.toPx()), Offset(tx, y + 4.dp.toPx()), line)
                    }
                    if (home != null) {
                        val hx = inset + width * home
                        drawRect(KineticColors.Paper, Offset(hx - line, y - 11.dp.toPx()), Size(line * 2, 5.dp.toPx()))
                    }
                    drawLine(KineticColors.Accent, Offset(inset, y), Offset(x, y), 3.dp.toPx())
                    drawRect(KineticColors.Accent, Offset(x - 1.5.dp.toPx(), y - 10.dp.toPx()), Size(3.dp.toPx(), 20.dp.toPx()))
                },
        )
    }
}

/**
 * Equal-width mono tabs over a hairline. The selected label steps up in weight and an
 * accent bar slides under it on the roll spring.
 */
@Composable
fun <T> KineticTabs(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val index by animateFloatAsState(
        targetValue = options.indexOf(selected).toFloat(),
        animationSpec = motionSpring(KineticMotion.RollDamping, KineticMotion.RollStiffness),
        label = "tabIndicator",
    )
    Row(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .drawBehind {
                val line = KineticSpacing.Hairline.toPx()
                drawLine(KineticColors.Line, Offset(0f, size.height - line / 2), Offset(size.width, size.height - line / 2), line)
                val w = size.width / options.size
                drawRect(KineticColors.Accent, Offset(w * index, size.height - 2.dp.toPx()), Size(w, 2.dp.toPx()))
            },
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(remember { MutableInteractionSource() }, null, role = Role.Tab) { onSelect(option) }
                    .semantics { this.selected = isSelected },
                contentAlignment = Alignment.Center,
            ) {
                KineticEmphasis(
                    label(option).uppercase(),
                    emphasized = isSelected,
                    style = KineticType.Meta.copy(color = KineticColors.Muted),
                    emphasisColor = KineticColors.Paper,
                    emphasisWeight = FontWeight.Black,
                )
            }
        }
    }
}
