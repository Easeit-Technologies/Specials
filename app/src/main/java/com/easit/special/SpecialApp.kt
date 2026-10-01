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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.easit.special.bundles.BundleScreen
import com.easit.special.home.HomeScreen
import com.easit.special.playground.PlaygroundScreen
import com.easit.special.styles.bento.lesson.BentoLessonScreen
import com.easit.special.styles.brutal.lesson.BrutalLessonScreen
import com.easit.special.styles.clay.lesson.ClayLessonScreen
import com.easit.special.styles.glass.lesson.GlassLessonScreen
import com.easit.special.styles.kinetic.lesson.KineticLessonScreen
import com.easit.special.styles.shader.lesson.ShaderLessonScreen

/** Where the app can go. [corner] is the style tile's radius, so it opens without a clipping jump. */
enum class Destination(val corner: Dp) {
    Home(0.dp),
    Glassmorphism(28.dp),
    NeoBrutalism(12.dp),
    KineticType(0.dp),
    AuroraShaders(24.dp),
    Claymorphism(32.dp),
    BentoMotion(28.dp),
    /** Matches the playground tile's corner (LabShapes.Tile). */
    Playground(20.dp),
}

/** App shell: the style catalogue, and each style's lesson opening out of its tile. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SpecialApp() {
    var destination by rememberSaveable { mutableStateOf(Destination.Home) }
    var bundleId by rememberSaveable { mutableStateOf<String?>(null) }
    bundleId?.let { BundleScreen(it, onClose = { bundleId = null }) }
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
                    clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(style.corner)),
                )
            }
            val back = { destination = Destination.Home }
            when (target) {
                Destination.Home -> HomeScreen(onOpen = { destination = it }, styleTile = tile)
                Destination.Glassmorphism -> GlassLessonScreen(onBack = back, modifier = tile(target), onBundle = { bundleId = "glassmorphism" })
                Destination.NeoBrutalism -> BrutalLessonScreen(onBack = back, modifier = tile(target), onBundle = { bundleId = "neo-brutalism" })
                Destination.KineticType -> KineticLessonScreen(onBack = back, modifier = tile(target), onBundle = { bundleId = "kinetic-type" })
                Destination.AuroraShaders -> ShaderLessonScreen(onBack = back, modifier = tile(target), onBundle = { bundleId = "aurora-shaders" })
                Destination.Claymorphism -> ClayLessonScreen(onBack = back, modifier = tile(target), onBundle = { bundleId = "claymorphism" })
                Destination.BentoMotion -> BentoLessonScreen(onBack = back, modifier = tile(target), onBundle = { bundleId = "bento-motion" })
                Destination.Playground -> PlaygroundScreen(onBack = back, modifier = tile(target))
            }
        }
    }
}
