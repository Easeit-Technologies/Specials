package com.easit.special.styles.brutal.lesson

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.easit.special.styles.brutal.BrutalChip
import com.easit.special.styles.brutal.BrutalColors
import com.easit.special.styles.brutal.BrutalSpacing
import com.easit.special.styles.brutal.BrutalType

/** A slider made of blocks: outlined track, yellow fill, a square thumb on a hard shadow. */
@Composable
fun BrutalSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onChange by rememberUpdatedState(onValueChange)
    val currentRange by rememberUpdatedState(range)
    val fraction = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)

    Column(modifier) {
        Row(Modifier.fillMaxWidth()) {
            Text(label.uppercase(), style = BrutalType.Mono, modifier = Modifier.weight(1f))
            Text(valueText, style = BrutalType.Mono)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(34.dp)
                .semantics {
                    contentDescription = label
                    stateDescription = valueText
                    progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                    setProgress { target -> onChange(target.coerceIn(range)); true }
                }
                .pointerInput(Unit) {
                    val thumb = 11.dp.toPx()
                    fun emit(x: Float) {
                        val f = ((x - thumb) / (size.width - thumb * 2 - 3.dp.toPx())).coerceIn(0f, 1f)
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
                    }
                }
                .drawBehind {
                    val thumb = 11.dp.toPx()
                    val line = 3.dp.toPx()
                    val shadow = 3.dp.toPx()
                    val trackHeight = 12.dp.toPx()
                    val y = size.height / 2
                    val usable = size.width - thumb * 2 - shadow
                    val x = thumb + usable * fraction
                    val trackTop = Offset(thumb, y - trackHeight / 2)
                    val track = Size(usable, trackHeight)
                    val corner = CornerRadius(trackHeight / 2)
                    drawRoundRect(BrutalColors.White, trackTop, track, corner)
                    drawRoundRect(BrutalColors.Yellow, trackTop, Size(x - thumb, trackHeight), corner)
                    drawRoundRect(BrutalColors.Ink, trackTop, track, corner, style = Stroke(line))
                    val knob = Offset(x - thumb, y - thumb)
                    val knobSize = Size(thumb * 2, thumb * 2)
                    drawRoundRect(BrutalColors.Ink, knob + Offset(shadow, shadow), knobSize, CornerRadius(4.dp.toPx()))
                    drawRoundRect(BrutalColors.White, knob, knobSize, CornerRadius(4.dp.toPx()))
                    drawRoundRect(BrutalColors.Ink, knob, knobSize, CornerRadius(4.dp.toPx()), style = Stroke(line))
                },
        )
    }
}

/** Equal-width chips acting as a segmented control. */
@Composable
fun <T> BrutalSegments(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.spacedBy(BrutalSpacing.S)) {
        options.forEach { option ->
            BrutalChip(
                text = label(option),
                selected = option == selected,
                onClick = { onSelect(option) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}
