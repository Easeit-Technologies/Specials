package com.easit.special.styles.clay

import com.easit.special.testing.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/** Fails whenever the Kotlin tokens and bundles/claymorphism drift apart. */
class ClayTokensTest {

    private val t = DesignTokens("claymorphism")

    private val tones = mapOf(
        "milk" to ClayColors.Milk,
        "peach" to ClayColors.Peach,
        "mint" to ClayColors.Mint,
        "sky" to ClayColors.Sky,
        "lilac" to ClayColors.Lilac,
        "butter" to ClayColors.Butter,
    )

    @Test
    fun colours() {
        t.assertColor("color.background", ClayColors.Background)
        t.assertColor("color.ink", ClayColors.Ink)
        t.assertColor("color.ink-soft", ClayColors.InkSoft)
        t.assertColor("color.highlight", ClayColors.Highlight)
        tones.forEach { (name, tone) ->
            t.assertColor("color.$name.fill", tone.fill)
            t.assertColor("color.$name.deep", tone.deep)
        }
        assertEquals(listOf(ClayColors.Peach, ClayColors.Mint, ClayColors.Sky, ClayColors.Lilac, ClayColors.Butter), ClayColors.Pastels)
    }

    @Test
    fun clayRecipe() {
        val clay = ClayStyle.Default
        t.assertDp("clay.depth", clay.depth)
        t.assertNumber("clay.highlight", clay.highlight)
        t.assertNumber("clay.shade", clay.shade)
        t.assertNumber("clay.squish", clay.squish)
        t.assertNumber("clay.tint", clay.tint)
        t.assertNumber("light.angle", clay.lightAngle)
        t.assertDp("radius.card", clay.radius)

        t.assertNumber("clay.shadow-blur", ClayRecipe.ShadowBlur)
        t.assertNumber("clay.shadow-alpha", ClayRecipe.ShadowAlpha)
        t.assertNumber("clay.inner-offset", ClayRecipe.InnerOffset)
        t.assertNumber("clay.inner-blur", ClayRecipe.InnerBlur)
        t.assertNumber("clay.well-darken", ClayRecipe.WellDarken)
    }

    @Test
    fun expandedExampleMatchesTheRecipe() {
        val clay = ClayStyle.Default
        val light = clay.light
        val layers = t.token("clay.example").getJSONArray("\$value")
        val outer = layers.getJSONObject(0)
        val depth = clay.depth.value
        assertEquals(-light.x * depth, outer.getJSONObject("offsetX").getDouble("value").toFloat(), 0.01f)
        assertEquals(-light.y * depth, outer.getJSONObject("offsetY").getDouble("value").toFloat(), 0.01f)
        assertEquals(depth * ClayRecipe.ShadowBlur, outer.getJSONObject("blur").getDouble("value").toFloat(), 0.01f)
        assertEquals(ClayRecipe.ShadowAlpha, outer.getJSONObject("color").getDouble("alpha").toFloat(), 0.001f)

        val highlight = layers.getJSONObject(1)
        assertEquals(-light.x * depth * ClayRecipe.InnerOffset, highlight.getJSONObject("offsetX").getDouble("value").toFloat(), 0.01f)
        assertEquals(clay.highlight, highlight.getJSONObject("color").getDouble("alpha").toFloat(), 0.001f)

        val shade = layers.getJSONObject(2)
        assertEquals(light.y * depth * ClayRecipe.InnerOffset, shade.getJSONObject("offsetY").getDouble("value").toFloat(), 0.01f)
        assertEquals(clay.shade, shade.getJSONObject("color").getDouble("alpha").toFloat(), 0.001f)
    }

    @Test
    fun shapesAndSpacing() {
        t.assertDp("radius.card", ClayRadius.Card)
        t.assertDp("radius.inner", ClayRadius.Inner)
        t.assertDp("radius.pill", ClayRadius.Pill)

        t.assertDp("spacing.xs", ClaySpacing.Xs)
        t.assertDp("spacing.s", ClaySpacing.S)
        t.assertDp("spacing.m", ClaySpacing.M)
        t.assertDp("spacing.l", ClaySpacing.L)
        t.assertDp("spacing.xl", ClaySpacing.Xl)
        t.assertDp("spacing.xxl", ClaySpacing.Xxl)
        t.assertDp("spacing.huge", ClaySpacing.Huge)
        t.assertDp("spacing.gutter", ClaySpacing.Gutter)
        t.assertDp("spacing.card-padding", ClaySpacing.CardPadding)
    }

    @Test
    fun type() {
        t.assertType("display", ClayType.Display)
        t.assertType("title", ClayType.Title)
        t.assertType("body", ClayType.Body)
        t.assertType("label", ClayType.Label)
        t.assertType("caption", ClayType.Caption)
        t.assertType("numeric", ClayType.Numeric)
    }

    @Test
    fun motion() {
        t.assertSpring("squash", ClayMotion.SquashDamping, ClayMotion.SquashStiffness)
        t.assertSpring("jelly", ClayMotion.JellyDamping, ClayMotion.JellyStiffness)
        t.assertSpring("knob", ClayMotion.KnobDamping, ClayMotion.KnobStiffness)
        t.assertSpring("dough", ClayMotion.DoughDamping, ClayMotion.DoughStiffness)

        val press = t.motion.getJSONObject("press")
        assertEquals(press.getDouble("squish"), ClayStyle.Default.squish.toDouble(), 0.001)
        assertEquals(press.getDouble("lift"), ClayMotion.PressLift.toDouble(), 0.001)
        assertEquals(press.getInt("tapMs"), ClayMotion.TapMillis)
        val scale = press.getJSONObject("scale")
        assertEquals(scale.getDouble("card"), ClayMotion.SquishCard.toDouble(), 0.001)
        assertEquals(scale.getDouble("button"), ClayMotion.SquishButton.toDouble(), 0.001)
        assertEquals(scale.getDouble("iconButton"), ClayMotion.SquishIconButton.toDouble(), 0.001)
        assertEquals(scale.getDouble("well"), ClayMotion.SquishWell.toDouble(), 0.001)
        assertEquals(scale.getDouble("sliderThumb"), ClayMotion.SquishThumb.toDouble(), 0.001)
        assertEquals(scale.getDouble("switchKnob"), ClayMotion.SquishKnob.toDouble(), 0.001)

        val entrance = t.motion.getJSONObject("entrance")
        assertEquals(entrance.getInt("staggerMs"), ClayMotion.StaggerMillis)
        val from = entrance.getJSONObject("from")
        assertEquals(from.getDouble("translateY"), ClayMotion.EnterRise.value.toDouble(), 0.001)
        assertEquals(from.getDouble("scaleX"), ClayMotion.EnterScaleX.toDouble(), 0.001)
        assertEquals(from.getDouble("scaleY"), ClayMotion.EnterScaleY.toDouble(), 0.001)

        val knob = t.motion.getJSONObject("knob")
        assertEquals(knob.getDouble("stretch"), ClayMotion.KnobStretch.toDouble(), 0.001)
        assertEquals(knob.getDouble("segmentStretch"), ClayMotion.SegmentStretch.toDouble(), 0.001)

        val ambient = t.motion.getJSONObject("ambient")
        assertEquals(ambient.getJSONObject("float").getDouble("periodSeconds"), ClayMotion.FloatPeriodSeconds.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("float").getDouble("amplitudePx"), ClayMotion.FloatAmplitude.value.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("morph").getDouble("periodSeconds"), ClayMotion.MorphPeriodSeconds.toDouble(), 0.001)
    }
}
