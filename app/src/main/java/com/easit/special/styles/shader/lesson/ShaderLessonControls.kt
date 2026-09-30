package com.easit.special.styles.shader.lesson

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.easit.special.styles.shader.LocalShaderStyle
import com.easit.special.styles.shader.ShaderChip
import com.easit.special.styles.shader.ShaderColors
import com.easit.special.styles.shader.ShaderSpacing
import com.easit.special.styles.shader.ShaderType

/**
 * A slider drawn with light: a hairline rail, the filled part lit with the aurora
 * hues, and a pale thumb with a halo. [warn] tints the value when the setting
 * has crossed into trap territory.
 */
@Composable
fun ShaderSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    warn: Boolean = false,
) {
    val onChange by rememberUpdatedState(onValueChange)
    val currentRange by rememberUpdatedState(range)
    val palette = LocalShaderStyle.current.palette
    val fraction = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)

    Column(modifier) {
        Row(Modifier.fillMaxWidth()) {
            Text(label.uppercase(), style = ShaderType.Caption.copy(color = ShaderColors.ContentSecondary), modifier = Modifier.weight(1f))
            Text(valueText, style = ShaderType.Mono.copy(fontSize = ShaderType.Caption.fontSize, color = if (warn) palette[3] else ShaderColors.ContentPrimary))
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
                    val inset = 10.dp.toPx()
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
                    }
                }
                .drawBehind {
                    val inset = 10.dp.toPx()
                    val y = size.height / 2
                    val rail = 3.dp.toPx()
                    val usable = size.width - inset * 2
                    val x = inset + usable * fraction
                    val corner = CornerRadius(rail / 2)
                    drawRoundRect(Color.White.copy(alpha = 0.12f), Offset(inset, y - rail / 2), Size(usable, rail), corner)
                    drawRoundRect(
                        Brush.horizontalGradient(palette, startX = inset, endX = inset + usable),
                        Offset(inset, y - rail / 2),
                        Size(x - inset, rail),
                        corner,
                    )
                    val halo = if (warn) palette[3] else palette[0]
                    drawCircle(Brush.radialGradient(listOf(halo.copy(alpha = 0.45f), Color.Transparent), center = Offset(x, y), radius = 16.dp.toPx()), 16.dp.toPx(), Offset(x, y))
                    drawCircle(ShaderColors.ContentPrimary, 7.dp.toPx(), Offset(x, y))
                },
        )
    }
}

/** Equal-width chips acting as a segmented control. */
@Composable
fun <T> ShaderSegments(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShaderSpacing.S)) {
        options.forEach { option ->
            ShaderChip(
                text = label(option),
                selected = option == selected,
                onClick = { onSelect(option) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
