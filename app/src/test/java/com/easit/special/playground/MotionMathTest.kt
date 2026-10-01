package com.easit.special.playground

import com.easit.special.styles.glass.GlassMotion
import com.easit.special.testing.DesignTokens
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * The playground's numbers are what designers copy into production, so each is
 * checked against the physics it claims to describe, not just against itself.
 */
class MotionMathTest {

    private val glassSurface = SpringParams(GlassMotion.SurfaceDamping, GlassMotion.SurfaceStiffness)

    /** The highest point of the real trajectory, sampled every 0.1 ms. */
    private fun SpringParams.peak(seconds: Double = 5.0): Double =
        (0..(seconds * 10_000).toInt()).maxOf { positionAt(it / 10_000.0) }

    @Test
    fun startsAtRestAtZeroAndSettlesOnOne() {
        listOf(0.1f, 0.5f, 0.8f, 1f).forEach { z ->
            val spring = SpringParams(z, 380f)
            assertEquals(0.0, spring.positionAt(0.0), 1e-12)
            // Zero initial velocity: the first 0.1 ms barely moves.
            assertTrue(spring.positionAt(0.0001) < 1e-4)
            assertEquals(1.0, spring.positionAt(30.0), 1e-6)
        }
    }

    @Test
    fun criticallyDampedNeverOvershoots() {
        val critical = SpringParams(1f, 380f)
        assertEquals(0.0, critical.overshoot, 0.0)
        assertTrue(critical.peak() <= 1.0 + 1e-12)
    }

    @Test
    fun overdampedNeverOvershootsAndOnlyClimbs() {
        val critical = SpringParams(1f, 50f)
        val samples = (0..2000).map { critical.positionAt(it / 400.0) }
        assertTrue(samples.zipWithNext().all { (a, b) -> b >= a })
        // The overdamped branch of the closed form (ζ > 1, beyond the slider) agrees too.
        val over = SpringParams(1.6f, 300f)
        assertEquals(0.0, over.overshoot, 0.0)
        val overSamples = (0..2000).map { over.positionAt(it / 400.0) }
        assertTrue(overSamples.zipWithNext().all { (a, b) -> b >= a })
        assertTrue(overSamples.last() in 0.99..1.0)
    }

    @Test
    fun halfDampedOvershootsAbout16Percent() {
        val spring = SpringParams(0.5f, 380f)
        assertEquals(0.163, spring.overshoot, 0.0005)
        // The closed form matches the trajectory's real peak, at t = π / ωd.
        assertEquals(1 + spring.overshoot, spring.peak(), 1e-5)
        val peakTime = PI / (sqrt(380.0) * sqrt(1 - 0.25))
        assertEquals(1 + spring.overshoot, spring.positionAt(peakTime), 1e-9)
    }

    @Test
    fun overshootMatchesTrajectoryAcrossTheSlider() {
        listOf(0.1f, 0.3f, 0.55f, 0.8f, 0.95f).forEach { z ->
            val spring = SpringParams(z, 600f)
            assertEquals("ζ $z", 1 + spring.overshoot, spring.peak(), 1e-5)
        }
    }

    @Test
    fun criticallyDampedSettleTime() {
        // (1 + ωt)e^(−ωt) = 0.01 at ωt = 6.63835; ω = √100 = 10.
        assertEquals(0.663835, SpringParams(1f, 100f).settleSeconds(), 1e-5)
        // Settle time scales with 1/√stiffness: four times stiffer settles twice as fast.
        assertEquals(0.663835 / 2, SpringParams(1f, 400f).settleSeconds(), 1e-5)
    }

    @Test
    fun settleTimeIsTheLastExitFromTheOnePercentBand() {
        listOf(0.1f, 0.3f, 0.5f, 0.8f, 0.99f, 1f).forEach { z ->
            val spring = SpringParams(z, 380f)
            val settle = spring.settleSeconds()
            // At the settle time the spring is exactly on the band's edge…
            assertEquals("ζ $z edge", 0.01, abs(1 - spring.positionAt(settle)), 1e-6)
            // …and never leaves it afterwards.
            val after = (1..20_000).map { settle + it * settle * 2 / 20_000 }
            assertTrue("ζ $z stays", after.all { abs(1 - spring.positionAt(it)) <= 0.01 + 1e-9 })
        }
    }

    @Test
    fun swiftUiResponseIsTheUndampedPeriod() {
        assertEquals(0.3223206, SpringParams(0.8f, 380f).response, 1e-6)
        assertEquals(2 * PI / 10, SpringParams(0.5f, 100f).response, 1e-12)
        // Response is the period at ζ → 0; damping only lengthens the real swing.
        val spring = SpringParams(0.3f, 380f)
        val z = spring.dampingRatio.toDouble()
        assertEquals(spring.response / sqrt(1 - z * z), spring.dampedPeriod!!, 1e-9)
    }

    @Test
    fun cssLinearStartsAtZeroEndsAtOneWithMonotonicStops() {
        listOf(glassSurface, SpringParams(0.3f, 380f), SpringParams(1f, 1200f), SpringParams(0.1f, 50f)).forEach { spring ->
            val linear = spring.cssLinear()
            val stops = linear.stops
            assertEquals(0.0, stops.first().value, 0.0)
            assertEquals(0.0, stops.first().at, 0.0)
            assertEquals(1.0, stops.last().value, 0.0)
            assertEquals(1.0, stops.last().at, 0.0)
            assertTrue(stops.zipWithNext().all { (a, b) -> b.at > a.at })
            assertTrue(stops.size in 31..121)
            assertEquals((spring.settleSeconds() * 1000).toInt().toDouble(), linear.durationMillis.toDouble(), 1.0)
            // Every stop but the last sits on the real spring.
            stops.dropLast(1).forEach { stop ->
                assertEquals(spring.positionAt(stop.at * spring.settleSeconds()), stop.value, 1e-12)
            }
        }
    }

    @Test
    fun cssLinearHasAbout30StopsAndMoreForBouncySprings() {
        assertEquals(31, glassSurface.cssLinear().stops.size)
        // A spring that keeps wobbling gets at least 10 stops per swing, so no wobble is lost.
        val wobbly = SpringParams(0.15f, 380f)
        val swings = wobbly.settleSeconds() / wobbly.dampedPeriod!!
        assertTrue(wobbly.cssLinear().stops.size - 1 >= (swings * 10).toInt())
        assertTrue(wobbly.cssLinear().stops.size > 31)
        // …up to a cap.
        assertEquals(41, SpringParams(0.1f, 50f).cssLinear(maxSegments = 40).stops.size)
    }

    @Test
    fun cssLinearPeakKeepsTheOvershoot() {
        val spring = SpringParams(0.5f, 380f)
        val peak = spring.cssLinear().stops.maxOf { it.value }
        assertEquals(1 + spring.overshoot, peak, 0.01)
    }

    @Test
    fun numberFormatting() {
        assertEquals("0.8", formatNumber(0.8f.toDouble()))
        assertEquals("380", formatNumber(380.0))
        assertEquals("0.163", formatNumber(0.16303))
        assertEquals("1.001", formatNumber(1.0005))
        assertEquals("0", formatNumber(-0.0001))
        assertEquals("-0.5", formatNumber(-0.5))
        assertEquals("0.32", formatNumber(0.3223, 2))
        assertEquals("0.80", formatFixed(0.8, 2))
        assertEquals("16.3", formatFixed(16.303, 1))
        assertEquals("0.0", formatFixed(0.0, 1))
    }

    @Test
    fun formattingIgnoresTheDeviceLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("0.25", formatNumber(0.25))
            assertEquals("0.50", formatFixed(0.5, 2))
            assertFalse(cssLinearFunction(glassSurface.cssLinear()).contains(Regex("\\d,\\d")))
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun cubicBezierSolvesLikeBrowsers() {
        val ease = CubicBezier(0.25f, 0.1f, 0.25f, 1f)
        // CSS `ease` at 50% of the time is 80.2% of the way.
        assertEquals(0.8024, ease.valueAt(0.5f).toDouble(), 0.0005)
        val linear = CubicBezier(0f, 0f, 1f, 1f)
        listOf(0f, 0.1f, 0.37f, 0.9f, 1f).forEach { assertEquals(it, linear.valueAt(it), 1e-5f) }
        // Overshooting handles overshoot the target, and still land on 1.
        val back = CubicBezier(0.34f, 1.56f, 0.64f, 1f)
        assertTrue((0..100).maxOf { back.valueAt(it / 100f) } > 1.05f)
        assertEquals(1f, back.valueAt(1f), 0f)
    }

    @Test
    fun stiffnessSliderIsLogarithmic() {
        assertEquals(MinStiffness, stiffnessAt(0f), 1e-3f)
        assertEquals(MaxStiffness, stiffnessAt(1f), 1e-2f)
        assertEquals(sqrt(MinStiffness * MaxStiffness), stiffnessAt(0.5f), 1e-2f)
        listOf(50f, 380f, 900f, 2000f).forEach { assertEquals(it, stiffnessAt(stiffnessFraction(it)), it * 1e-5f) }
    }

    @Test
    fun springExports() {
        val compose = springCode(ExportPlatform.Compose, glassSurface)
        assertTrue(compose, "dampingRatio = 0.8f" in compose && "stiffness = 380f" in compose)

        val swift = springCode(ExportPlatform.SwiftUi, glassSurface)
        assertTrue(swift, ".spring(response: 0.322, dampingFraction: 0.8)" in swift)

        val flutter = springCode(ExportPlatform.Flutter, glassSurface)
        assertTrue(flutter, "stiffness: 380.0" in flutter && "ratio: 0.8" in flutter && "mass: 1.0" in flutter)

        val css = springCode(ExportPlatform.Css, glassSurface)
        val settle = (glassSurface.settleSeconds() * 1000).toInt()
        assertTrue(css, "--spring-duration: ${settle}ms;" in css || "--spring-duration: ${settle + 1}ms;" in css)
        val linear = Regex("--spring-easing: linear\\(([^)]*)\\)").find(css)!!.groupValues[1].split(',').map { it.trim().toDouble() }
        assertEquals(31, linear.size)
        assertEquals(0.0, linear.first(), 0.0)
        assertEquals(1.0, linear.last(), 0.0)
    }

    @Test
    fun easingExports() {
        val bezier = CubicBezier(0.22f, 1f, 0.36f, 1f)
        assertTrue("CubicBezierEasing(0.22f, 1f, 0.36f, 1f)" in easingCode(ExportPlatform.Compose, bezier, 420))
        assertTrue("durationMillis = 420," in easingCode(ExportPlatform.Compose, bezier, 420))
        val css = easingCode(ExportPlatform.Css, bezier, 420)
        assertTrue(css, "cubic-bezier(0.22, 1, 0.36, 1)" in css && "420ms" in css)
        assertTrue(".timingCurve(0.22, 1, 0.36, 1, duration: 0.42)" in easingCode(ExportPlatform.SwiftUi, bezier, 420))
        val flutter = easingCode(ExportPlatform.Flutter, bezier, 420)
        assertTrue(flutter, "Cubic(0.22, 1.0, 0.36, 1.0)" in flutter && "Duration(milliseconds: 420)" in flutter)
        val overshoot = CubicBezier(0.3f, -0.5f, 0.5f, 1.5f)
        assertTrue("CubicBezierEasing(0.3f, -0.5f, 0.5f, 1.5f)" in easingCode(ExportPlatform.Compose, overshoot, 300))
    }

    @Test
    fun springPresetsCoverEveryNamedSpringInEveryBundle() {
        assertEquals(SpringPresets.size, SpringPresets.map { it.label }.toSet().size)
        listOf("Glass · surface", "Brutal · drop", "Clay · jelly", "Aurora · tilt", "Bento · place", "Kinetic · rise").forEach { label ->
            assertTrue(label, SpringPresets.any { it.label == label })
        }
        Bundles.forEach { (group, bundle) ->
            val springs = DesignTokens(bundle).motion.getJSONObject("springs")
            val presets = SpringPresets.filter { it.group == group }
            assertEquals("$group springs", springs.keys().asSequence().toSet(), presets.map { it.name }.toSet())
            presets.forEach { preset ->
                val json = springs.getJSONObject(preset.name)
                assertEquals(preset.label, json.getDouble("dampingRatio"), preset.spring.dampingRatio.toDouble(), 0.001)
                assertEquals(preset.label, json.getDouble("stiffness"), preset.spring.stiffness.toDouble(), 0.001)
            }
        }
    }

    @Test
    fun easingPresetsMatchTheBundlesMotionJson() {
        Bundles.forEach { (group, bundle) ->
            val motion = DesignTokens(bundle).motion
            val springs = motion.getJSONObject("springs")
            // Every spring's approximation is offered…
            springs.keys().asSequence().toSet().forEach { name ->
                assertTrue("$group · $name", EasingPresets.any { it.group == group && it.name == name })
            }
            // …and every style preset says exactly what its motion.json says.
            EasingPresets.filter { it.group == group }.forEach { preset ->
                val (node, durationKey) = when {
                    springs.has(preset.name) -> springs.getJSONObject(preset.name).getJSONObject("approximation") to "durationMs"
                    preset.label == "Kinetic · rule" -> motion.getJSONObject("entrance").getJSONObject("rule") to "durationMs"
                    preset.label == "Aurora · ripple" -> motion.getJSONObject("ripple") to "durationMs"
                    preset.label == "Bento · live" -> motion.getJSONObject("live") to "drawMs"
                    else -> error("No motion.json source for ${preset.label}")
                }
                assertBezier(preset, node, durationKey)
            }
        }
    }

    private fun assertBezier(preset: EasingPreset, node: JSONObject, durationKey: String) {
        val points = node.getJSONArray("cubicBezier")
        val b = preset.bezier
        listOf(b.x1, b.y1, b.x2, b.y2).forEachIndexed { i, v ->
            assertEquals("${preset.label} [$i]", points.getDouble(i), v.toDouble(), 0.0005)
        }
        assertEquals("${preset.label} duration", node.getInt(durationKey), preset.durationMillis)
    }

    private companion object {
        val Bundles = listOf(
            "Glass" to "glassmorphism",
            "Brutal" to "neo-brutalism",
            "Kinetic" to "kinetic-type",
            "Aurora" to "aurora-shaders",
            "Clay" to "claymorphism",
            "Bento" to "bento-motion",
        )
    }
}
