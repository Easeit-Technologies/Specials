package com.easit.special.playground

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.easit.special.core.motion.motionTween

enum class PlaygroundTab(val label: String) { Spring("Spring"), Easing("Easing"), Export("Export") }

/**
 * The motion playground: tune any spring or cubic-bézier, watch it in slow motion
 * against its curve, start from the styles' own motion, and export it as code for
 * Compose, CSS, SwiftUI and Flutter.
 */
@Composable
fun PlaygroundScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var tab by remember { mutableStateOf(PlaygroundTab.Spring) }
    var spring by remember { mutableStateOf(SpringPresets.first().spring) }
    var pinned by remember { mutableStateOf<SpringParams?>(null) }
    val firstEasing = EasingPresets.first()
    var bezier by remember { mutableStateOf(firstEasing.bezier) }
    var durationMillis by remember { mutableIntStateOf(firstEasing.durationMillis) }
    var speed by remember { mutableFloatStateOf(1f) }
    var source by remember { mutableStateOf(ExportSource.Spring) }
    // Each tab keeps its scroll position while you hop between them.
    val scrolls = PlaygroundTab.entries.associateWith { rememberScrollState() }

    val enter = motionTween<Float>(220, 60)
    val exit = motionTween<Float>(120)

    Column(
        modifier
            .fillMaxSize()
            .background(LabColors.Base),
    ) {
        TopBar(onBack)
        LabTabs(
            tabs = PlaygroundTab.entries,
            selected = tab,
            label = { it.label },
            onSelect = {
                // Export shows whichever motion you were just tuning.
                if (it == PlaygroundTab.Spring) source = ExportSource.Spring
                if (it == PlaygroundTab.Easing) source = ExportSource.Easing
                tab = it
            },
            modifier = Modifier.padding(horizontal = LabSpacing.Gutter),
        )
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn(enter) togetherWith fadeOut(exit) },
            modifier = Modifier.weight(1f),
            label = "playgroundTab",
        ) { current ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrolls.getValue(current))
                    .padding(horizontal = LabSpacing.Gutter)
                    .padding(top = LabSpacing.L),
            ) {
                when (current) {
                    PlaygroundTab.Spring -> SpringTab(
                        spring = spring,
                        onSpring = { spring = it },
                        pinned = pinned,
                        onPinned = { pinned = it },
                        speed = speed,
                        onSpeed = { speed = it },
                    )
                    PlaygroundTab.Easing -> EasingTab(
                        bezier = bezier,
                        onBezier = { bezier = it },
                        durationMillis = durationMillis,
                        onDuration = { durationMillis = it },
                        speed = speed,
                        onSpeed = { speed = it },
                    )
                    PlaygroundTab.Export -> ExportTab(
                        source = source,
                        onSource = { source = it },
                        spring = spring,
                        bezier = bezier,
                        durationMillis = durationMillis,
                    )
                }
                Spacer(Modifier.navigationBarsPadding().height(LabSpacing.Xl))
            }
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = LabSpacing.S, vertical = LabSpacing.S),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(LabSpacing.Touch)
                .clip(CircleShape)
                .clickable(onClickLabel = "Back", role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LabColors.ContentPrimary)
        }
        Spacer(Modifier.width(LabSpacing.Xs))
        Column(Modifier.weight(1f)) {
            Text("Motion playground", style = LabType.Title)
            Text("SPRINGS · CURVES · CODE", style = LabType.Caption)
        }
    }
}
