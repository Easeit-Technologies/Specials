package com.easit.special

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.easit.special.home.HomeScreen
import com.easit.special.styles.glass.GlassShapes
import com.easit.special.styles.glass.lesson.GlassLessonScreen

enum class Destination { Home, Glassmorphism }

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
            val tile = Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState("style/glassmorphism"),
                animatedVisibilityScope = this@AnimatedContent,
                clipInOverlayDuringTransition = OverlayClip(GlassShapes.Card),
            )
            when (target) {
                Destination.Home -> HomeScreen(
                    onOpenGlass = { destination = Destination.Glassmorphism },
                    styleTile = tile,
                )
                Destination.Glassmorphism -> GlassLessonScreen(
                    onBack = { destination = Destination.Home },
                    modifier = tile,
                )
            }
        }
    }
}
