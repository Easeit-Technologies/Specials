package com.easit.special.styles.clay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The catalogue tile for claymorphism: a slab of the lavender table itself, with a
 * few lumps of clay sitting on it. Self-contained, so it reads on any backdrop,
 * including the dark home screen. The whole tile squishes when pressed.
 */
@Composable
fun ClayTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ClayCard(modifier, tone = TileTone, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClayBadge("05", tone = ClayColors.Butter)
            Spacer(Modifier.weight(1f))
            ClayBadge("Lesson · Bundle", tone = ClayColors.Milk)
        }
        Spacer(Modifier.height(ClaySpacing.S))
        LumpsIllustration(Modifier.fillMaxWidth().height(104.dp))
        Spacer(Modifier.height(ClaySpacing.S))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Claymorphism", style = ClayType.Title.copy(fontSize = 24.sp, lineHeight = 30.sp))
                Text("Soft, squishy, pressable depth.", style = ClayType.Body)
            }
            Spacer(Modifier.width(ClaySpacing.M))
            ClayIconButton(onClick = onClick, contentDescription = null, tone = ClayColors.Peach, size = 48.dp) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = ClayColors.Ink, modifier = Modifier.size(20.dp))
            }
        }
    }
}

private val TileTone = ClayTone(ClayColors.Background, ClayColors.Milk.deep)

/** A floating blob, a pill with a knob pressed into it, and a pebble: the style in one glance. */
@Composable
private fun LumpsIllustration(modifier: Modifier) {
    Box(modifier) {
        ClayBlob(Modifier.size(96.dp, 104.dp), tone = ClayColors.Lilac)
        ClaySurface(
            Modifier.align(Alignment.CenterStart).offset(x = 112.dp, y = (-10).dp).size(112.dp, 48.dp),
            tone = ClayColors.Mint,
            shape = ClayShapes.Pill,
        ) {
            ClayInset(Modifier.padding(8.dp), ClayShapes.Pill) {
                ClaySurface(Modifier.align(Alignment.CenterEnd).padding(3.dp).size(26.dp), tone = ClayColors.Milk, shape = CircleShape) {}
            }
        }
        ClaySurface(
            Modifier.align(Alignment.CenterStart).offset(x = 150.dp, y = 34.dp).size(34.dp),
            tone = ClayColors.Peach,
            shape = CircleShape,
        ) {}
        ClayBlob(
            Modifier.align(Alignment.TopEnd).offset(x = (-8).dp).size(52.dp, 64.dp),
            tone = ClayColors.Butter,
            wobble = 0f,
            phase = 1.7f,
        )
    }
}
