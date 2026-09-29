package com.easit.special.styles.brutal

import com.easit.special.testing.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/** Fails whenever the Kotlin tokens and bundles/neo-brutalism drift apart. */
class BrutalTokensTest {

    private val t = DesignTokens("neo-brutalism")

    @Test
    fun colours() {
        t.assertColor("color.paper", BrutalColors.Paper)
        t.assertColor("color.ink", BrutalColors.Ink)
        t.assertColor("color.white", BrutalColors.White)
        t.assertColor("color.pop.yellow", BrutalColors.Yellow)
        t.assertColor("color.pop.pink", BrutalColors.Pink)
        t.assertColor("color.pop.blue", BrutalColors.Blue)
        t.assertColor("color.pop.green", BrutalColors.Green)
        t.assertColor("color.pop.lilac", BrutalColors.Lilac)
        t.assertColor("color.pop.orange", BrutalColors.Orange)
        t.assertColor("color.redline", BrutalColors.Redline)
    }

    @Test
    fun blockRecipe() {
        val block = BrutalStyle.Default
        t.assertDp("block.border", block.border)
        t.assertDp("block.radius", block.radius)
        t.assertNumber("block.tilt", block.tilt)
        t.assertColor("color.ink", block.ink)

        val shadow = t.token("block.shadow").getJSONObject("\$value")
        assertEquals(shadow.getJSONObject("offsetX").getDouble("value"), block.shadow.value.toDouble(), 0.001)
        assertEquals(shadow.getJSONObject("offsetY").getDouble("value"), block.shadow.value.toDouble(), 0.001)
        assertEquals(shadow.getJSONObject("blur").getDouble("value"), block.shadowBlur.value.toDouble(), 0.001)
    }

    @Test
    fun spacing() {
        t.assertDp("spacing.xs", BrutalSpacing.Xs)
        t.assertDp("spacing.s", BrutalSpacing.S)
        t.assertDp("spacing.m", BrutalSpacing.M)
        t.assertDp("spacing.l", BrutalSpacing.L)
        t.assertDp("spacing.xl", BrutalSpacing.Xl)
        t.assertDp("spacing.xxl", BrutalSpacing.Xxl)
        t.assertDp("spacing.huge", BrutalSpacing.Huge)
        t.assertDp("spacing.gutter", BrutalSpacing.Gutter)
        t.assertDp("spacing.card-padding", BrutalSpacing.CardPadding)
    }

    @Test
    fun type() {
        t.assertType("display", BrutalType.Display)
        t.assertType("title", BrutalType.Title)
        t.assertType("body", BrutalType.Body)
        t.assertType("label", BrutalType.Label)
        t.assertType("mono", BrutalType.Mono)
        t.assertType("numeric", BrutalType.Numeric)
    }

    @Test
    fun motion() {
        t.assertSpring("drop", BrutalMotion.DropDamping, BrutalMotion.DropStiffness)
        t.assertSpring("press", BrutalMotion.PressDamping, BrutalMotion.PressStiffness)
        t.assertSpring("pop", BrutalMotion.PopDamping, BrutalMotion.PopStiffness)

        val entrance = t.motion.getJSONObject("entrance")
        assertEquals(entrance.getInt("staggerMs"), BrutalMotion.StaggerMillis)
        assertEquals(entrance.getJSONObject("from").getDouble("translateY"), -BrutalMotion.EnterDrop.value.toDouble(), 0.001)
        assertEquals(entrance.getJSONObject("from").getDouble("scale"), BrutalMotion.EnterScale.toDouble(), 0.001)

        val ambient = t.motion.getJSONObject("ambient")
        assertEquals(ambient.getJSONObject("marquee").getDouble("speedPxPerSecond"), BrutalMotion.MarqueeSpeedPerSecond.value.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("sticker").getDouble("turnSeconds"), BrutalMotion.StickerTurnSeconds.toDouble(), 0.001)
    }
}
