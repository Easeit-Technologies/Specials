package com.easit.special.styles.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * The bundle is the product: an AI given tokens.json must get exactly what the
 * app draws. This fails whenever the Kotlin tokens and the bundle drift apart.
 */
class GlassTokensTest {

    private val bundle = File(System.getProperty("special.repoRoot") ?: "..", "bundles/glassmorphism")
    private val tokens = JSONObject(File(bundle, "tokens.json").readText())
    private val motion = JSONObject(File(bundle, "motion.json").readText())

    private fun token(path: String): JSONObject =
        path.split('.').fold(tokens) { node, key -> node.getJSONObject(key) }

    private fun number(path: String): Double {
        val value = token(path).get("\$value")
        return if (value is JSONObject) value.getDouble("value") else (value as Number).toDouble()
    }

    private fun assertColor(path: String, actual: Color) {
        val value = token(path).getJSONObject("\$value")
        val hex = value.getString("hex").removePrefix("#")
        val expected = Color((0xFF000000 or hex.toLong(16)).toInt()).copy(alpha = value.getDouble("alpha").toFloat())
        assertEquals("$path rgb", expected.copy(alpha = 1f).toArgb(), actual.copy(alpha = 1f).toArgb())
        assertEquals("$path alpha", expected.alpha, actual.alpha, 0.005f)
    }

    private fun assertDp(path: String, actual: Dp) = assertEquals(path, number(path), actual.value.toDouble(), 0.001)

    @Test
    fun colours() {
        assertColor("color.backdrop.base", GlassColors.Base)
        assertColor("color.backdrop.violet", GlassColors.Violet)
        assertColor("color.backdrop.sky", GlassColors.Sky)
        assertColor("color.backdrop.pink", GlassColors.Pink)
        assertColor("color.backdrop.amber", GlassColors.Amber)
        assertColor("color.content.primary", GlassColors.ContentPrimary)
        assertColor("color.content.secondary", GlassColors.ContentSecondary)
        assertColor("color.content.tertiary", GlassColors.ContentTertiary)
        assertColor("color.content.accent", GlassColors.Accent)
    }

    @Test
    fun paneRecipe() {
        val glass = GlassStyle.Default
        assertDp("glass.blur", glass.blur)
        assertEquals(number("glass.saturation"), glass.saturation.toDouble(), 0.001)
        assertColor("glass.tint-top", glass.tintTop)
        assertColor("glass.tint-bottom", glass.tintBottom)
        assertColor("glass.highlight", glass.highlight)
        assertEquals(number("glass.grain"), glass.grain.toDouble(), 0.001)
        assertColor("glass.stroke-top", glass.strokeTop)
        assertColor("glass.stroke-bottom", glass.strokeBottom)
        assertDp("glass.stroke-width", glass.strokeWidth)

        val shadow = token("glass.shadow").getJSONObject("\$value")
        assertEquals(shadow.getJSONObject("color").getDouble("alpha"), glass.shadowColor.alpha.toDouble(), 0.005)
        assertEquals(shadow.getJSONObject("blur").getDouble("value"), glass.shadowRadius.value.toDouble(), 0.001)
        assertEquals(shadow.getJSONObject("offsetY").getDouble("value"), glass.shadowOffsetY.value.toDouble(), 0.001)

        val fill = GlassStyle.Fill
        assertColor("fill.tint-top", fill.tintTop)
        assertColor("fill.tint-bottom", fill.tintBottom)
        assertColor("fill.stroke-top", fill.strokeTop)
        assertColor("fill.stroke-bottom", fill.strokeBottom)
    }

    @Test
    fun radiiAndSpacing() {
        assertDp("radius.sheet", GlassRadius.Sheet)
        assertDp("radius.card", GlassRadius.Card)
        assertDp("radius.inner", GlassRadius.Inner)
        assertDp("radius.pill", GlassRadius.Pill)
        assertDp("spacing.xs", GlassSpacing.Xs)
        assertDp("spacing.s", GlassSpacing.S)
        assertDp("spacing.m", GlassSpacing.M)
        assertDp("spacing.l", GlassSpacing.L)
        assertDp("spacing.xl", GlassSpacing.Xl)
        assertDp("spacing.xxl", GlassSpacing.Xxl)
        assertDp("spacing.huge", GlassSpacing.Huge)
        assertDp("spacing.gutter", GlassSpacing.Gutter)
        assertDp("spacing.card-padding", GlassSpacing.CardPadding)
    }

    @Test
    fun type() {
        val styles = mapOf(
            "display" to GlassType.Display,
            "title" to GlassType.Title,
            "body" to GlassType.Body,
            "label" to GlassType.Label,
            "caption" to GlassType.Caption,
            "numeric" to GlassType.Numeric,
        )
        styles.forEach { (name, style) ->
            val value = token("type.$name").getJSONObject("\$value")
            assertEquals("$name size", value.getJSONObject("fontSize").getDouble("value"), style.fontSize.value.toDouble(), 0.001)
            assertEquals("$name line height", value.getDouble("lineHeight"), style.lineHeight.value.toDouble(), 0.001)
            assertEquals("$name weight", value.getInt("fontWeight"), style.fontWeight?.weight)
            assertEquals("$name tracking", value.getJSONObject("letterSpacing").getDouble("value"), style.letterSpacing.value.let { if (it.isNaN()) 0.0 else it.toDouble() }, 0.001)
        }
    }

    @Test
    fun motion() {
        val springs = motion.getJSONObject("springs")
        fun assertSpring(name: String, damping: Float, stiffness: Float) {
            val spring = springs.getJSONObject(name)
            assertEquals("$name damping", spring.getDouble("dampingRatio"), damping.toDouble(), 0.001)
            assertEquals("$name stiffness", spring.getDouble("stiffness"), stiffness.toDouble(), 0.001)
        }
        assertSpring("surface", GlassMotion.SurfaceDamping, GlassMotion.SurfaceStiffness)
        assertSpring("press", GlassMotion.PressDamping, GlassMotion.PressStiffness)
        assertSpring("indicator", GlassMotion.IndicatorDamping, GlassMotion.IndicatorStiffness)

        assertEquals(motion.getJSONObject("press").getDouble("scale"), GlassMotion.PressScale.toDouble(), 0.001)
        val entrance = motion.getJSONObject("entrance")
        assertEquals(entrance.getInt("staggerMs"), GlassMotion.StaggerMillis)
        assertEquals(entrance.getJSONObject("from").getDouble("translateY"), GlassMotion.EnterRise.value.toDouble(), 0.001)
        assertEquals(entrance.getJSONObject("from").getDouble("scale"), GlassMotion.EnterScale.toDouble(), 0.001)
        assertEquals(motion.getJSONObject("backdrop").getDouble("loopSeconds"), GlassMotion.BackdropLoopSeconds.toDouble(), 0.001)
    }
}
