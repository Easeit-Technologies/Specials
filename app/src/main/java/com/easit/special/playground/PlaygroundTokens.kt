package com.easit.special.playground

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * The playground is a lab, not a style: the app's own deep background, hairlines
 * instead of fills, monospace for every number, and one accent (the theme's sky).
 * It stays out of the way so the motion is the only thing that moves.
 */

object LabColors {
    /** The app background (ui/theme). */
    val Base = Color(0xFF070B1A)
    val Panel = Color(0xFF0B1124)
    val Inset = Color(0xFF060918)
    val Hairline = Color.White.copy(alpha = 0.10f)
    val HairlineStrong = Color.White.copy(alpha = 0.20f)
    val Grid = Color.White.copy(alpha = 0.05f)
    val ContentPrimary = Color.White.copy(alpha = 0.94f)
    val ContentSecondary = Color.White.copy(alpha = 0.68f)
    val ContentTertiary = Color.White.copy(alpha = 0.52f)
    /** The theme's primary. The only colour on screen; it marks what moves and what is selected. */
    val Accent = Color(0xFF7DD3FC)
    val AccentQuiet = Accent.copy(alpha = 0.14f)
    /** The pinned comparison spring: drawn in white, dashed, never in a second colour. */
    val Compare = Color.White.copy(alpha = 0.55f)
}

object LabType {
    val Title = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp, color = LabColors.ContentPrimary)
    val Label = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = LabColors.ContentPrimary)
    val Body = TextStyle(fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal, color = LabColors.ContentSecondary)
    /** Small uppercase section labels. */
    val Caption = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp, color = LabColors.ContentTertiary)
    /** Numbers in running text and on controls. */
    val Mono = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace, color = LabColors.ContentPrimary)
    /** The big read-outs under a curve. */
    val Readout = TextStyle(fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace, letterSpacing = (-0.4).sp, color = LabColors.ContentPrimary)
    /** Exported code. */
    val Code = TextStyle(fontSize = 12.sp, lineHeight = 18.sp, fontFamily = FontFamily.Monospace, color = LabColors.ContentPrimary)
}

object LabSpacing {
    val Gutter = 16.dp
    val Xs = 4.dp
    val S = 8.dp
    val M = 12.dp
    val L = 16.dp
    val Xl = 24.dp
    val Hairline = 1.dp
    /** Every control's touch target. */
    val Touch = 48.dp
}

object LabShapes {
    /** The catalogue tile's corner; [com.easit.special.Destination.Playground] opens from it. */
    val Tile = RoundedCornerShape(20.dp)
    val Panel = RoundedCornerShape(16.dp)
    val Control = RoundedCornerShape(10.dp)
}
