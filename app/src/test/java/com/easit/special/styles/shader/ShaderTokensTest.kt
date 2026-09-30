package com.easit.special.styles.shader

import com.easit.special.testing.DesignTokens
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The bundle is the product: an AI given tokens.json and motion.json must get exactly
 * the shaders the app runs. This fails whenever the Kotlin tokens and the bundle drift apart.
 */
class ShaderTokensTest {

    private val t = DesignTokens("aurora-shaders")

    @Test
    fun colours() {
        t.assertColor("color.void", ShaderColors.Void)
        t.assertColor("color.deep", ShaderColors.Deep)
        t.assertColor("color.aurora.mint", ShaderColors.Mint)
        t.assertColor("color.aurora.azure", ShaderColors.Azure)
        t.assertColor("color.aurora.violet", ShaderColors.Violet)
        t.assertColor("color.aurora.rose", ShaderColors.Rose)
        t.assertColor("color.content.primary", ShaderColors.ContentPrimary)
        t.assertColor("color.content.secondary", ShaderColors.ContentSecondary)
        t.assertColor("color.content.tertiary", ShaderColors.ContentTertiary)
        t.assertColor("color.surface.panel", ShaderColors.Panel)
        t.assertColor("color.surface.edge", ShaderColors.Edge)
        assertEquals(listOf(ShaderColors.Mint, ShaderColors.Azure, ShaderColors.Violet, ShaderColors.Rose), ShaderColors.Aurora)
    }

    @Test
    fun shaderUniforms() {
        val style = ShaderStyle.Default
        t.assertNumber("shader.flow", style.flow)
        t.assertNumber("shader.scale", style.scale)
        t.assertNumber("shader.warp", style.warp)
        t.assertNumber("shader.intensity", style.intensity)
        t.assertNumber("shader.grain", style.grain)
        t.assertNumber("shader.hue-shift", style.hueShift)
        t.assertNumber("shader.veil", style.veil)
        t.assertNumber("shader.foil", style.foil)
        t.assertNumber("shader.glow", style.glow)
        t.assertDp("shader.aberration", style.aberration)
        t.assertNumber("shader.render-scale", style.renderScale)
        t.assertNumber("card.aspect", CardAspect)
        assertEquals(false, style.forceFallback)
    }

    @Test
    fun radiiAndSpacing() {
        t.assertDp("radius.panel", ShaderRadius.Panel)
        t.assertDp("radius.card", ShaderRadius.Card)
        t.assertDp("radius.inner", ShaderRadius.Inner)
        t.assertDp("radius.pill", ShaderRadius.Pill)
        t.assertDp("spacing.xs", ShaderSpacing.Xs)
        t.assertDp("spacing.s", ShaderSpacing.S)
        t.assertDp("spacing.m", ShaderSpacing.M)
        t.assertDp("spacing.l", ShaderSpacing.L)
        t.assertDp("spacing.xl", ShaderSpacing.Xl)
        t.assertDp("spacing.xxl", ShaderSpacing.Xxl)
        t.assertDp("spacing.huge", ShaderSpacing.Huge)
        t.assertDp("spacing.gutter", ShaderSpacing.Gutter)
        t.assertDp("spacing.panel-padding", ShaderSpacing.PanelPadding)
    }

    @Test
    fun type() {
        t.assertType("display", ShaderType.Display)
        t.assertType("title", ShaderType.Title)
        t.assertType("body", ShaderType.Body)
        t.assertType("label", ShaderType.Label)
        t.assertType("caption", ShaderType.Caption)
        t.assertType("numeric", ShaderType.Numeric)
        t.assertType("mono", ShaderType.Mono)
    }

    @Test
    fun motion() {
        t.assertSpring("emerge", ShaderMotion.EmergeDamping, ShaderMotion.EmergeStiffness)
        t.assertSpring("tilt", ShaderMotion.TiltDamping, ShaderMotion.TiltStiffness)
        t.assertSpring("press", ShaderMotion.PressDamping, ShaderMotion.PressStiffness)

        val press = t.motion.getJSONObject("press")
        assertEquals(press.getDouble("scale"), ShaderMotion.PressScale.toDouble(), 0.001)
        assertEquals(press.getDouble("glowBoost"), ShaderMotion.PressGlowBoost.toDouble(), 0.001)

        val entrance = t.motion.getJSONObject("entrance")
        assertEquals(entrance.getInt("staggerMs"), ShaderMotion.StaggerMillis)
        assertEquals(entrance.getJSONObject("from").getDouble("translateY"), ShaderMotion.EnterRise.value.toDouble(), 0.001)
        assertEquals(entrance.getJSONObject("from").getDouble("blur"), ShaderMotion.EnterBlur.value.toDouble(), 0.001)

        val tilt = t.motion.getJSONObject("tilt")
        assertEquals(tilt.getDouble("maxDegrees"), ShaderMotion.TiltDegrees.toDouble(), 0.001)
        assertEquals(tilt.getDouble("cameraDistance"), ShaderMotion.TiltCameraDistance.toDouble(), 0.001)

        val ripple = t.motion.getJSONObject("ripple")
        assertEquals(ripple.getInt("durationMs"), ShaderMotion.RippleMillis)
        assertEquals(ripple.getDouble("amplitudePx"), ShaderMotion.RippleAmplitude.value.toDouble(), 0.001)
        assertEquals(ripple.getDouble("widthPx"), ShaderMotion.RippleWidth.value.toDouble(), 0.001)

        val ambient = t.motion.getJSONObject("ambient")
        assertEquals(ambient.getJSONObject("flow").getDouble("noiseUnitsPerSecond"), ShaderStyle.Default.flow.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("shimmer").getDouble("turnSeconds"), ShaderMotion.ShimmerTurnSeconds.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("grain").getInt("fps"), ShaderMotion.GrainFps)
        assertEquals(ambient.getJSONObject("foilDrift").getDouble("loopSeconds"), ShaderMotion.FoilDriftSeconds.toDouble(), 0.001)
        assertEquals(ambient.getJSONObject("aberration").getDouble("loopSeconds"), ShaderMotion.AberrationWobbleSeconds.toDouble(), 0.001)
    }

    @Test
    fun hueRotationMatchesCss() {
        // hue-rotate(0) is identity and hue-rotate(360) comes back round.
        assertEquals(ShaderColors.Mint, ShaderColors.Mint.hueRotated(0f))
        val full = ShaderColors.Violet.hueRotated(360f)
        assertEquals(ShaderColors.Violet.red, full.red, 0.01f)
        assertEquals(ShaderColors.Violet.green, full.green, 0.01f)
        assertEquals(ShaderColors.Violet.blue, full.blue, 0.01f)
    }
}
