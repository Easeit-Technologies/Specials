package com.easit.special.styles.bento.lesson

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.easit.special.styles.bento.BentoColors
import com.easit.special.styles.bento.BentoType

/** A slider for the lesson's night sheet: a thin track, an accent fill and a white thumb. */
@Composable
fun BentoSlider(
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
            Text(label.uppercase(), style = BentoType.Caption.copy(color = BentoColors.OnNightSecondary), modifier = Modifier.weight(1f))
            Text(valueText, style = BentoType.Label.copy(color = BentoColors.OnNight))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(30.dp)
                .semantics {
                    contentDescription = label
                    stateDescription = valueText
                    progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                    setProgress { target -> onChange(target.coerceIn(range)); true }
                }
                .pointerInput(Unit) {
                    val thumb = 10.dp.toPx()
                    fun emit(x: Float) {
                        val f = ((x - thumb) / (size.width - thumb * 2)).coerceIn(0f, 1f)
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
                    val thumb = 10.dp.toPx()
                    val track = 4.dp.toPx()
                    val y = size.height / 2
                    val usable = size.width - thumb * 2
                    val x = thumb + usable * fraction
                    val corner = CornerRadius(track / 2)
                    drawRoundRect(Color.White.copy(alpha = 0.14f), Offset(thumb, y - track / 2), Size(usable, track), corner)
                    drawRoundRect(BentoColors.Accent, Offset(thumb, y - track / 2), Size(x - thumb, track), corner)
                    drawCircle(Color.Black.copy(alpha = 0.25f), thumb + 1.dp.toPx(), Offset(x, y + 1.dp.toPx()))
                    drawCircle(Color.White, thumb, Offset(x, y))
                },
        )
    }
}
