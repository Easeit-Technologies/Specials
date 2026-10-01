package com.easit.special.styles.glass

import com.easit.special.testing.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The bundle is the product: an AI given tokens.json must get exactly what the
 * app draws. This fails whenever the Kotlin tokens and the bundle drift apart.
 */
class GlassTokensTest {

    private val t = DesignTokens("glassmorphism")

    @Test
    fun colours() {
        t.assertColor("color.backdrop.base", GlassColors.Base)
        t.assertColor("color.backdrop.violet", GlassColors.Violet)
        t.assertColor("color.backdrop.sky", GlassColors.Sky)
        t.assertColor("color.backdrop.pink", GlassColors.Pink)
        t.assertColor("color.backdrop.amber", GlassColors.Amber)
        t.assertColor("color.content.primary", GlassColors.ContentPrimary)
        t.assertColor("color.content.secondary", GlassColors.ContentSecondary)
        t.assertColor("color.content.tertiary", GlassColors.ContentTertiary)
        t.assertColor("color.content.accent", GlassColors.Accent)
    }

    @Test
    fun paneRecipe() {
        val glass = GlassStyle.Default
        t.assertDp("glass.blur", glass.blur)
        t.assertNumber("glass.saturation", glass.saturation)
        t.assertColor("glass.tint-top", glass.tintTop)
        t.assertColor("glass.tint-bottom", glass.tintBottom)
        t.assertColor("glass.shade", glass.shade)
        t.assertColor("glass.highlight", glass.highlight)
        t.assertNumber("glass.grain", glass.grain)
        t.assertColor("glass.stroke-top", glass.strokeTop)
        t.assertColor("glass.stroke-bottom", glass.strokeBottom)
        t.assertDp("glass.stroke-width", glass.strokeWidth)

        val shadow = t.token("glass.shadow").getJSONObject("\$value")
        assertEquals(shadow.getJSONObject("color").getDouble("alpha"), glass.shadowColor.alpha.toDouble(), 0.005)
        assertEquals(shadow.getJSONObject("blur").getDouble("value"), glass.shadowRadius.value.toDouble(), 0.001)
        assertEquals(shadow.getJSONObject("offsetY").getDouble("value"), glass.shadowOffsetY.value.toDouble(), 0.001)

        val fill = GlassStyle.Fill
        t.assertColor("fill.tint-top", fill.tintTop)
        t.assertColor("fill.tint-bottom", fill.tintBottom)
        t.assertColor("fill.stroke-top", fill.strokeTop)
        t.assertColor("fill.stroke-bottom", fill.strokeBottom)
    }

    @Test
    fun radiiAndSpacing() {
        t.assertDp("radius.sheet", GlassRadius.Sheet)
        t.assertDp("radius.card", GlassRadius.Card)
        t.assertDp("radius.inner", GlassRadius.Inner)
        t.assertDp("radius.pill", GlassRadius.Pill)
        t.assertDp("spacing.xs", GlassSpacing.Xs)
        t.assertDp("spacing.s", GlassSpacing.S)
        t.assertDp("spacing.m", GlassSpacing.M)
        t.assertDp("spacing.l", GlassSpacing.L)
        t.assertDp("spacing.xl", GlassSpacing.Xl)
        t.assertDp("spacing.xxl", GlassSpacing.Xxl)
        t.assertDp("spacing.huge", GlassSpacing.Huge)
        t.assertDp("spacing.gutter", GlassSpacing.Gutter)
        t.assertDp("spacing.card-padding", GlassSpacing.CardPadding)
    }

    @Test
    fun type() {
        t.assertType("display", GlassType.Display)
        t.assertType("title", GlassType.Title)
        t.assertType("body", GlassType.Body)
        t.assertType("label", GlassType.Label)
        t.assertType("caption", GlassType.Caption)
        t.assertType("numeric", GlassType.Numeric)
    }

    @Test
    fun motion() {
        t.assertSpring("surface", GlassMotion.SurfaceDamping, GlassMotion.SurfaceStiffness)
        t.assertSpring("press", GlassMotion.PressDamping, GlassMotion.PressStiffness)
        t.assertSpring("indicator", GlassMotion.IndicatorDamping, GlassMotion.IndicatorStiffness)

        assertEquals(t.motion.getJSONObject("press").getDouble("scale"), GlassMotion.PressScale.toDouble(), 0.001)
        val entrance = t.motion.getJSONObject("entrance")
        assertEquals(entrance.getInt("staggerMs"), GlassMotion.StaggerMillis)
        assertEquals(entrance.getJSONObject("from").getDouble("translateY"), GlassMotion.EnterRise.value.toDouble(), 0.001)
        assertEquals(entrance.getJSONObject("from").getDouble("scale"), GlassMotion.EnterScale.toDouble(), 0.001)
        assertEquals(t.motion.getJSONObject("backdrop").getDouble("loopSeconds"), GlassMotion.BackdropLoopSeconds.toDouble(), 0.001)
        assertEquals(t.motion.getJSONObject("backdrop").getDouble("intensity"), GlassMotion.BackdropIntensity.toDouble(), 0.001)
        val veil = t.motion.getJSONObject("backdrop").getJSONObject("topVeil")
        assertEquals(veil.getDouble("opacity"), GlassMotion.BackdropTopVeil.toDouble(), 0.001)
        assertEquals(veil.getDouble("extent"), GlassMotion.BackdropTopVeilExtent.toDouble(), 0.001)
    }
}
