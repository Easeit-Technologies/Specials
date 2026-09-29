package com.easit.special.styles.glass.lesson

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.easit.special.styles.glass.GlassColors
import com.easit.special.styles.glass.GlassMotion
import com.easit.special.styles.glass.GlassShapes
import com.easit.special.styles.glass.GlassStyle
import com.easit.special.styles.glass.GlassType
import com.easit.special.styles.glass.glass
import kotlin.math.roundToInt

/** A compact slider in the glass language: hairline track, glowing fill, soft white thumb. */
@Composable
fun LessonSlider(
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
            Text(label, style = GlassType.Label, modifier = Modifier.weight(1f))
            Text(valueText, style = GlassType.Caption.copy(color = GlassColors.ContentSecondary))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(28.dp)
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
                    drawRoundRect(
                        Color.White.copy(alpha = 0.16f),
                        Offset(thumb, y - track / 2),
                        Size(usable, track),
                        CornerRadius(track / 2),
                    )
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(GlassColors.Accent.copy(alpha = 0.6f), Color.White), startX = thumb, endX = x),
                        Offset(thumb, y - track / 2),
                        Size(x - thumb, track),
                        CornerRadius(track / 2),
                    )
                    drawCircle(Color.Black.copy(alpha = 0.25f), thumb + 2.dp.toPx(), Offset(x, y + 2.dp.toPx()))
                    drawCircle(Color.White, thumb, Offset(x, y))
                },
        )
    }
}

/** A segmented control whose selection lens slides between options. */
@Composable
fun <T> LessonTabs(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position by animateFloatAsState(
        targetValue = options.indexOf(selected).toFloat(),
        animationSpec = spring(GlassMotion.IndicatorDamping, GlassMotion.IndicatorStiffness),
        label = "tabLens",
    )
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(GlassShapes.Pill)
            .background(Color.White.copy(alpha = 0.06f))
            .padding(3.dp),
    ) {
        val itemWidth = maxWidth / options.size
        Box(
            Modifier
                .offset { IntOffset((position * itemWidth.toPx()).roundToInt(), 0) }
                .width(itemWidth)
                .fillMaxHeight()
                .glass(null, GlassShapes.Pill, GlassStyle.Fill),
        )
        Row {
            options.forEach { option ->
                val color by animateColorAsState(
                    if (option == selected) GlassColors.ContentPrimary else GlassColors.ContentTertiary,
                    label = "tabText",
                )
                Box(
                    Modifier
                        .width(itemWidth)
                        .fillMaxHeight()
                        .clickable(remember { MutableInteractionSource() }, null, role = Role.Tab) { onSelect(option) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label(option), style = GlassType.Label.copy(color = color))
                }
            }
        }
    }
}

@Composable
fun LessonSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), style = GlassType.Caption, modifier = modifier)
    Spacer(Modifier.height(8.dp))
}
