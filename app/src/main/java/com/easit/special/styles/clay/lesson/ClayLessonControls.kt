package com.easit.special.styles.clay.lesson

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.easit.special.styles.clay.ClayColors
import com.easit.special.styles.clay.ClaySlider
import com.easit.special.styles.clay.ClayTone
import com.easit.special.styles.clay.ClayType

/** One compact row of the tuning panel: name, squishy slider, live value. */
@Composable
fun ClayLessonSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    tone: ClayTone = ClayColors.Peach,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = ClayType.Label.copy(fontSize = ClayType.Caption.fontSize), modifier = Modifier.width(84.dp), maxLines = 1)
        ClaySlider(
            value = value,
            onValueChange = onValueChange,
            range = range,
            tone = tone,
            label = label,
            valueText = valueText,
            modifier = Modifier.weight(1f).height(38.dp),
        )
        Text(
            valueText,
            style = ClayType.Caption,
            textAlign = TextAlign.End,
            modifier = Modifier.width(48.dp),
            maxLines = 1,
        )
    }
}

/** A compass name for a light bearing, for captions: 315 → "top-left". */
fun compass(bearing: Float): String {
    val names = listOf("top", "top-right", "right", "bottom-right", "bottom", "bottom-left", "left", "top-left")
    val index = (((bearing % 360f + 360f) % 360f + 22.5f) / 45f).toInt() % 8
    return names[index]
}
