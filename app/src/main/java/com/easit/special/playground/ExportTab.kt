package com.easit.special.playground

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Which motion the Export tab writes out. */
enum class ExportSource { Spring, Easing }

/** Export tab: the current spring or easing as copy-ready code for four platforms. */
@Composable
fun ExportTab(
    source: ExportSource,
    onSource: (ExportSource) -> Unit,
    spring: SpringParams,
    bezier: CubicBezier,
    durationMillis: Int,
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf<ExportPlatform?>(null) }
    LaunchedEffect(copied) {
        if (copied != null) {
            delay(1600)
            copied = null
        }
    }

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(LabSpacing.S)) {
            LabChip("Spring", selected = source == ExportSource.Spring, onClick = { onSource(ExportSource.Spring) })
            LabChip("Easing", selected = source == ExportSource.Easing, onClick = { onSource(ExportSource.Easing) })
        }
        Text(
            when (source) {
                ExportSource.Spring -> "ζ ${formatFixed(spring.dampingRatio.toDouble(), 2)} · k ${spring.stiffness.roundToInt()} · settles ${(spring.settleSeconds() * 1000).roundToInt()} ms"
                ExportSource.Easing -> "cubic-bezier(${bezier.arguments()}) · $durationMillis ms"
            },
            style = LabType.Mono.copy(color = LabColors.ContentSecondary),
            modifier = Modifier.padding(vertical = LabSpacing.Xs),
        )
        Spacer(Modifier.height(LabSpacing.S))

        ExportPlatform.entries.forEach { platform ->
            key(platform) {
                val code = when (source) {
                    ExportSource.Spring -> springCode(platform, spring)
                    ExportSource.Easing -> easingCode(platform, bezier, durationMillis)
                }
                LabPanel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(platform.label, style = LabType.Label, modifier = Modifier.weight(1f))
                        LabChip(
                            text = if (copied == platform) "Copied" else "Copy",
                            icon = if (copied == platform) Icons.Rounded.Check else null,
                            selected = copied == platform,
                            onClick = {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard.setPrimaryClip(ClipData.newPlainText("${platform.label} motion", code))
                                copied = platform
                            },
                        )
                    }
                    Spacer(Modifier.height(LabSpacing.S))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(LabShapes.Control)
                            .background(LabColors.Inset)
                            .border(LabSpacing.Hairline, LabColors.Hairline, LabShapes.Control)
                            .horizontalScroll(rememberScrollState())
                            .padding(LabSpacing.M),
                    ) {
                        SelectionContainer {
                            Text(code, style = LabType.Code, softWrap = false)
                        }
                    }
                }
                Spacer(Modifier.height(LabSpacing.M))
            }
        }
        Text(
            "Springs: Compose, SwiftUI and Flutter run the real physics. CSS can't, so its linear() is " +
                "sampled from the same spring over its settle time.",
            style = LabType.Body,
        )
    }
}
