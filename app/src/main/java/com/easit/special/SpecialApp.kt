package com.easit.special

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.easit.special.home.HomeScreen
import com.easit.special.styles.brutal.lesson.BrutalLessonScreen
import com.easit.special.styles.glass.lesson.GlassLessonScreen

enum class Destination { Home, Glassmorphism, NeoBrutalism }

/** App shell: the style catalogue, and each style's lesson opening out of its tile. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SpecialApp() {
    var destination by rememberSaveable { mutableStateOf(Destination.Home) }
    BackHandler(enabled = destination != Destination.Home) { destination = Destination.Home }

    SharedTransitionLayout {
        AnimatedContent(
            targetState = destination,
            transitionSpec = { fadeIn(tween(360)) togetherWith fadeOut(tween(360)) },
            label = "destination",
        ) { target ->
            val tile: @Composable (Destination) -> Modifier = { style ->
                Modifier.sharedBounds(
                    sharedContentState = rememberSharedContentState("style/${style.name}"),
                    animatedVisibilityScope = this@AnimatedContent,
                    clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(if (style == Destination.NeoBrutalism) 12.dp else 28.dp)),
                )
            }
            val back = { destination = Destination.Home }
            when (target) {
                Destination.Home -> HomeScreen(onOpen = { destination = it }, styleTile = tile)
                Destination.Glassmorphism -> GlassLessonScreen(onBack = back, modifier = tile(target))
                Destination.NeoBrutalism -> BrutalLessonScreen(onBack = back, modifier = tile(target))
            }
        }
    }
}
