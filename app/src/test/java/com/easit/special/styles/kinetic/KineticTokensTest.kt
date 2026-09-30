package com.easit.special.styles.kinetic

import com.easit.special.testing.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/** Fails whenever the Kotlin tokens and bundles/kinetic-type drift apart. */
class KineticTokensTest {

    private val t = DesignTokens("kinetic-type")

    @Test
    fun colours() {
        t.assertColor("color.ink", KineticColors.Ink)
        t.assertColor("color.raised", KineticColors.Raised)
        t.assertColor("color.paper", KineticColors.Paper)
        t.assertColor("color.muted", KineticColors.Muted)
        t.assertColor("color.line", KineticColors.Line)
        t.assertColor("color.edge", KineticColors.Edge)
        t.assertColor("color.accent", KineticColors.Accent)
    }

    @Test
    fun entranceRecipe() {
        val style = KineticStyle.Default
        t.assertNumber("kinetic.letter-stagger", style.letterStaggerMillis)
        t.assertNumber("kinetic.rise", style.rise)
        t.assertNumber("kinetic.tracking", style.tracking)
        t.assertNumber("kinetic.emphasis-scale", style.emphasisScale)
        t.assertNumber("kinetic.damping", style.damping)
        t.assertNumber("kinetic.fade", style.fade)

        // The recipe, the display type and the motion file all agree.
        assertEquals(style.tracking, KineticType.Display.letterSpacing.value, 0.001f)
        assertEquals(style.letterStaggerMillis, KineticMotion.LetterStaggerMillis.toFloat(), 0.001f)
        assertEquals(style.damping, KineticMotion.RiseDamping, 0.001f)
        val letters = t.motion.getJSONObject("entrance").getJSONObject("letters")
        assertEquals(letters.getInt("letterStaggerMs"), KineticMotion.LetterStaggerMillis)
        assertEquals(letters.getJSONObject("from").getDouble("rise"), style.rise.toDouble(), 0.001)
        assertEquals(letters.getJSONObject("from").getDouble("opacity"), 1.0 - style.fade, 0.001)
    }

    @Test
    fun shapeAndSpacing() {
        t.assertNumber("radius.none", 0f)
        t.assertDp("border.hairline", KineticSpacing.Hairline)
        t.assertDp("spacing.xs", KineticSpacing.Xs)
        t.assertDp("spacing.s", KineticSpacing.S)
        t.assertDp("spacing.m", KineticSpacing.M)
        t.assertDp("spacing.l", KineticSpacing.L)
        t.assertDp("spacing.xl", KineticSpacing.Xl)
        t.assertDp("spacing.xxl", KineticSpacing.Xxl)
        t.assertDp("spacing.huge", KineticSpacing.Huge)
        t.assertDp("spacing.section", KineticSpacing.Section)
        t.assertDp("spacing.gutter", KineticSpacing.Gutter)
    }

    @Test
    fun type() {
        t.assertType("display", KineticType.Display)
        t.assertType("headline", KineticType.Headline)
        t.assertType("title", KineticType.Title)
        t.assertType("body", KineticType.Body)
        t.assertType("label", KineticType.Label)
        t.assertType("meta", KineticType.Meta)
        t.assertType("numeric", KineticType.Numeric)
        assertEquals(
            t.token("type.numeric").getJSONObject("\$value").getString("fontFeatureSettings"),
            KineticType.Numeric.fontFeatureSettings,
        )
    }

    @Test
    fun springs() {
        t.assertSpring("rise", KineticMotion.RiseDamping, KineticMotion.RiseStiffness)
        t.assertSpring("roll", KineticMotion.RollDamping, KineticMotion.RollStiffness)
        t.assertSpring("emphasis", KineticMotion.EmphasisDamping, KineticMotion.EmphasisStiffness)
        t.assertSpring("press", KineticMotion.PressDamping, KineticMotion.PressStiffness)
        assertEquals(t.motion.getJSONObject("press").getDouble("scale"), KineticMotion.PressScale.toDouble(), 0.001)

        // The web approximation of the rise spring should last as long as the spring really does.
        val rise = LetterCurve(KineticMotion.RiseDamping, KineticMotion.RiseStiffness)
        val approximation = t.motion.getJSONObject("springs").getJSONObject("rise").getJSONObject("approximation")
        assertEquals(approximation.getDouble("durationMs"), rise.durationMillis.toDouble(), 20.0)
    }

    @Test
    fun choreography() {
        val m = t.motion
        val entrance = m.getJSONObject("entrance")
        assertEquals(entrance.getJSONObject("blocks").getInt("staggerMs"), KineticMotion.BlockStaggerMillis)
        assertEquals(entrance.getJSONObject("rule").getInt("durationMs"), KineticMotion.RuleMillis)

        val roll = m.getJSONObject("roll")
        assertEquals(roll.getInt("letterStaggerMs"), KineticMotion.RollStaggerMillis)
        assertEquals(roll.getInt("wordHoldMs"), KineticMotion.WordHoldMillis)
        assertEquals(m.getJSONObject("odometer").getInt("digitStaggerMs"), KineticMotion.DigitStaggerMillis)

        val scramble = m.getJSONObject("scramble")
        assertEquals(scramble.getInt("frameMs"), KineticMotion.ScrambleFrameMillis)
        assertEquals(scramble.getInt("durationMs"), KineticMotion.ScrambleMillis)
        assertEquals(scramble.getInt("staggerMs"), KineticMotion.ScrambleStaggerMillis)
        assertEquals(scramble.getString("glyphs"), KineticMotion.ScrambleGlyphs)

        val emphasis = m.getJSONObject("emphasis")
        assertEquals(emphasis.getDouble("scale"), KineticStyle.Default.emphasisScale.toDouble(), 0.001)
        assertEquals(emphasis.getDouble("trackingPx"), KineticMotion.EmphasisTracking.toDouble(), 0.001)

        val scroll = m.getJSONObject("scroll")
        assertEquals(scroll.getDouble("rangePx"), KineticMotion.ScrollRange.value.toDouble(), 0.001)
        assertEquals(scroll.getDouble("shiftPx"), KineticMotion.ScrollShift.value.toDouble(), 0.001)
        assertEquals(scroll.getDouble("trackingPx"), KineticMotion.ScrollTracking.toDouble(), 0.001)
        assertEquals(scroll.getDouble("circleTurnDegrees"), KineticMotion.ScrollCircleTurnDegrees.toDouble(), 0.001)

        val ambient = m.getJSONObject("ambient")
        assertEquals(ambient.getJSONObject("marquee").getDouble("speedPxPerSecond"), KineticMotion.MarqueeSpeedPerSecond.value.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("circle").getDouble("turnSeconds"), KineticMotion.CircleTurnSeconds.toDouble(), 0.001)
    }
}
