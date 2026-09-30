package com.easit.special.styles.bento

import com.easit.special.testing.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/** Fails whenever the Kotlin tokens and bundles/bento-motion drift apart. */
class BentoTokensTest {

    private val t = DesignTokens("bento-motion")

    @Test
    fun colours() {
        t.assertColor("color.page", BentoColors.Page)
        t.assertColor("color.tile", BentoColors.Tile)
        t.assertColor("color.night", BentoColors.Night)
        t.assertColor("color.accent", BentoColors.Accent)
        t.assertColor("color.ink", BentoColors.Ink)
        t.assertColor("color.ink-secondary", BentoColors.InkSecondary)
        t.assertColor("color.on-night", BentoColors.OnNight)
        t.assertColor("color.on-night-secondary", BentoColors.OnNightSecondary)
        t.assertColor("color.track", BentoColors.Track)
        t.assertColor("color.spec", BentoColors.Spec)
    }

    @Test
    fun gridRecipe() {
        val style = BentoStyle.Default
        t.assertNumber("grid.columns", style.columns.toFloat())
        t.assertDp("grid.gap", style.gap)
        t.assertDp("grid.gap-jitter", style.gapJitter)
        t.assertNumber("grid.row-aspect", 1f)
        t.assertDp("radius.tile", style.radius)
        t.assertDp("radius.tile", BentoRadius.Tile)
        t.assertDp("radius.inner", BentoRadius.Inner)
        t.assertDp("radius.sheet", BentoRadius.Sheet)
        // Concentric corners: what sits inside a tile is rounded by the tile's radius minus its padding.
        assertEquals(BentoRadius.Tile - BentoSpacing.TilePadding, BentoRadius.Inner)
    }

    @Test
    fun spacing() {
        t.assertDp("spacing.xs", BentoSpacing.Xs)
        t.assertDp("spacing.s", BentoSpacing.S)
        t.assertDp("spacing.m", BentoSpacing.M)
        t.assertDp("spacing.l", BentoSpacing.L)
        t.assertDp("spacing.xl", BentoSpacing.Xl)
        t.assertDp("spacing.xxl", BentoSpacing.Xxl)
        t.assertDp("spacing.huge", BentoSpacing.Huge)
        t.assertDp("spacing.gutter", BentoSpacing.Gutter)
        t.assertDp("spacing.tile-padding", BentoSpacing.TilePadding)
        t.assertDp("grid.gap", BentoSpacing.Gap)
    }

    @Test
    fun type() {
        t.assertType("display", BentoType.Display)
        t.assertType("title", BentoType.Title)
        t.assertType("body", BentoType.Body)
        t.assertType("label", BentoType.Label)
        t.assertType("caption", BentoType.Caption)
        t.assertType("numeric", BentoType.Numeric)
        t.assertType("hero", BentoType.Hero)
    }

    @Test
    fun motion() {
        t.assertSpring("place", BentoMotion.PlaceDamping, BentoMotion.PlaceStiffness)
        t.assertSpring("press", BentoMotion.PressDamping, BentoMotion.PressStiffness)
        assertEquals(BentoMotion.PlaceStiffness, BentoStyle.Default.stiffness, 0.001f)

        val wave = t.motion.getJSONObject("wave")
        assertEquals(wave.getInt("stepMsPerCell"), BentoMotion.WaveStepMillis)
        assertEquals(wave.getInt("stepMsPerCell"), BentoStyle.Default.waveStepMillis)
        assertEquals(wave.getJSONObject("from").getDouble("scale"), BentoMotion.WaveScale.toDouble(), 0.001)
        assertEquals(wave.getJSONObject("from").getDouble("pullPx"), BentoMotion.WavePull.value.toDouble(), 0.001)
        assertEquals(wave.getDouble("opaqueAt"), BentoMotion.WaveOpaqueAt.toDouble(), 0.001)

        assertEquals(t.motion.getJSONObject("reflow").getDouble("filteredAlpha"), BentoMotion.FilteredAlpha.toDouble(), 0.001)

        val expand = t.motion.getJSONObject("expand")
        assertEquals(expand.getJSONObject("detail").getInt("delayMs"), BentoMotion.DetailDelayMillis)
        assertEquals(expand.getJSONObject("detail").getInt("fadeMs"), BentoMotion.DetailFadeMillis)
        assertEquals(expand.getInt("scrollIntoViewAfterMs"), BentoMotion.ScrollIntoViewMillis)

        val press = t.motion.getJSONObject("press")
        assertEquals(press.getDouble("tileScale"), BentoMotion.PressScale.toDouble(), 0.001)
        assertEquals(press.getDouble("buttonScale"), BentoMotion.ButtonPressScale.toDouble(), 0.001)

        val live = t.motion.getJSONObject("live")
        assertEquals(live.getDouble("startsAtLanded"), BentoMotion.LiveStartsAt.toDouble(), 0.001)
        assertEquals(live.getInt("counterMs"), BentoMotion.CounterMillis)
        assertEquals(live.getInt("drawMs"), BentoMotion.DrawMillis)
        val curve = live.getJSONArray("cubicBezier")
        assertEquals(curve.getDouble(0), 0.2, 0.001)
        assertEquals(BentoMotion.LiveEasing.transform(0.5f).toDouble(), cubicBezierY(curve.getDouble(0), curve.getDouble(1), curve.getDouble(2), curve.getDouble(3), 0.5), 0.01)

        val ambient = t.motion.getJSONObject("ambient")
        assertEquals(ambient.getJSONObject("pulse").getDouble("periodSeconds"), BentoMotion.PulseSeconds.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("sun").getDouble("turnSeconds"), BentoMotion.RaysTurnSeconds.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("photo").getDouble("periodSeconds"), BentoMotion.PhotoDriftSeconds.toDouble(), 0.001)
    }

    /** The reference dashboard packs into six clean rows, exactly as the web replica's packer does. */
    @Test
    fun packing() {
        val spans = with(BentoSpan) { listOf(Large, Wide, Small, Tall, Large, Small, Large, Large, Wide) }
        val cells = packBento(spans, columns = 4)
        val expected = listOf(
            BentoCell(0, 0, BentoSpan.Large),
            BentoCell(2, 0, BentoSpan.Wide),
            BentoCell(2, 1, BentoSpan.Small),
            BentoCell(3, 1, BentoSpan.Tall),
            BentoCell(0, 2, BentoSpan.Large),
            BentoCell(2, 2, BentoSpan.Small),
            BentoCell(2, 3, BentoSpan.Large),
            BentoCell(0, 4, BentoSpan.Large),
            BentoCell(2, 5, BentoSpan.Wide),
        )
        assertEquals(expected, cells)
        assertEquals(24, cells.sumOf { it.span.columns * it.span.rows })

        // Holes are filled by growing a neighbour right, then down.
        val holed = packBento(listOf(BentoSpan.Wide, BentoSpan.Small), columns = 4)
        assertEquals(listOf(BentoCell(0, 0, BentoSpan.Wide), BentoCell(2, 0, BentoSpan(2, 1))), holed)
        // Spans wider than the grid clamp to it.
        assertEquals(BentoSpan(2, 2), packBento(listOf(BentoSpan(4, 2)), columns = 2).single().span)
    }

    private fun cubicBezierY(x1: Double, y1: Double, x2: Double, y2: Double, x: Double): Double {
        fun at(a: Double, b: Double, s: Double) = 3 * a * s * (1 - s) * (1 - s) + 3 * b * s * s * (1 - s) + s * s * s
        var lo = 0.0
        var hi = 1.0
        repeat(60) {
            val mid = (lo + hi) / 2
            if (at(x1, x2, mid) < x) lo = mid else hi = mid
        }
        return at(y1, y2, (lo + hi) / 2)
    }
}
