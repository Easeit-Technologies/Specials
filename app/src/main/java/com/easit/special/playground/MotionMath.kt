package com.easit.special.playground

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * The maths behind the playground, kept free of Compose so it runs in plain JVM
 * tests: spring physics, cubic-bézier solving, CSS linear() sampling, and the
 * number formatting every export shares.
 *
 * Springs here are Compose's springs: mass 1, released at rest, travelling from 0
 * to 1. Everything is computed in closed form, so a read-out never depends on a
 * frame rate.
 */

/** A spring as Compose describes it, with mass 1. */
data class SpringParams(val dampingRatio: Float, val stiffness: Float) {
    init {
        require(dampingRatio > 0f && stiffness > 0f) { "Spring needs positive damping and stiffness: $this" }
    }
}

/** Undamped angular frequency, √(stiffness / mass), in radians per second. */
val SpringParams.naturalFrequency: Double get() = sqrt(stiffness.toDouble())

/** Where the spring is [seconds] after release: 0 at the start, 1 at the target. */
fun SpringParams.positionAt(seconds: Double): Double {
    if (seconds <= 0.0) return 0.0
    val z = dampingRatio.toDouble()
    val w = naturalFrequency
    val remaining = when {
        z < 1.0 -> {
            val wd = w * sqrt(1 - z * z)
            exp(-z * w * seconds) * (cos(wd * seconds) + z * w / wd * sin(wd * seconds))
        }
        z == 1.0 -> (1 + w * seconds) * exp(-w * seconds)
        else -> {
            val spread = w * sqrt(z * z - 1)
            val slow = -z * w + spread
            val fast = -z * w - spread
            (fast * exp(slow * seconds) - slow * exp(fast * seconds)) / (fast - slow)
        }
    }
    return 1 - remaining
}

/**
 * How far past the target the spring travels, as a fraction of the distance
 * (0.163 is 16.3%). Only underdamped springs overshoot: e^(−πζ / √(1 − ζ²)).
 */
val SpringParams.overshoot: Double
    get() {
        val z = dampingRatio.toDouble()
        return if (z >= 1.0) 0.0 else exp(-PI * z / sqrt(1 - z * z))
    }

/**
 * Seconds until the spring stays within [tolerance] of the target for good
 * (1% of the travel by default). This is the "settles in" a learner sees.
 */
fun SpringParams.settleSeconds(tolerance: Double = 0.01): Double {
    require(tolerance > 0.0 && tolerance < 1.0) { "Tolerance must be between 0 and 1: $tolerance" }
    val z = dampingRatio.toDouble()
    val w = naturalFrequency
    fun error(t: Double) = abs(1 - positionAt(t))

    if (z >= 1.0) {
        // No overshoot: the error only shrinks, so one crossing to find.
        var high = 1 / w
        while (error(high) > tolerance) high *= 2
        return bisect(0.0, high) { error(it) > tolerance }
    }

    // Past this time even the decay envelope, e^(−ζωt) / √(1 − ζ²), is inside the band.
    val bound = ln(1 / (tolerance * sqrt(1 - z * z))) / (z * w)
    val period = 2 * PI / (w * sqrt(1 - z * z))
    val step = min(period / 64, bound / 512)
    // Walk back from the bound to the last moment the spring was still outside the band.
    var t = bound
    while (t > 0 && error(t) <= tolerance) t -= step
    if (t <= 0) return 0.0
    return bisect(t, min(t + step, bound)) { error(it) > tolerance }
}

/** The last time in [low]..[high] where [outside] holds, assuming it flips once. */
private inline fun bisect(low: Double, high: Double, outside: (Double) -> Boolean): Double {
    var a = low
    var b = high
    repeat(60) {
        val mid = (a + b) / 2
        if (outside(mid)) a = mid else b = mid
    }
    return (a + b) / 2
}

/**
 * SwiftUI's `response` for this spring: the period it would have undamped,
 * 2π / √(stiffness / mass), in seconds. SwiftUI's `dampingFraction` is the damping ratio.
 */
val SpringParams.response: Double get() = 2 * PI / naturalFrequency

/** The spring's oscillation period in seconds, or null if it never swings back. */
val SpringParams.dampedPeriod: Double?
    get() {
        val z = dampingRatio.toDouble()
        return if (z >= 1.0) null else 2 * PI / (naturalFrequency * sqrt(1 - z * z))
    }

/** One stop of a CSS `linear()` easing: [value] reached at [at] (0..1) of the duration. */
data class LinearStop(val value: Double, val at: Double)

/** A spring replayed as CSS `linear()`: evenly spaced stops over [durationMillis]. */
class CssLinear(val stops: List<LinearStop>, val durationMillis: Int)

/**
 * Samples the real spring for CSS `linear()`, from release until it settles.
 * About [minSegments] + 1 stops; bouncy springs get more (at least [StopsPerSwing]
 * per swing, up to [maxSegments]), so a wobble is never sampled away. The last stop
 * is exactly 1, where the spring rests.
 */
fun SpringParams.cssLinear(minSegments: Int = 30, maxSegments: Int = 120): CssLinear {
    val seconds = settleSeconds()
    val swings = dampedPeriod?.let { ceil(seconds / it * StopsPerSwing).toInt() } ?: 0
    val segments = min(max(minSegments, swings), maxSegments)
    val stops = (0..segments).map { i ->
        val at = i.toDouble() / segments
        LinearStop(value = if (i == segments) 1.0 else positionAt(at * seconds), at = at)
    }
    return CssLinear(stops, (seconds * 1000).roundToInt())
}

private const val StopsPerSwing = 10

/**
 * A CSS-style cubic-bézier easing from (0, 0) to (1, 1). The x values are time,
 * so they stay in 0..1; the y values may overshoot.
 */
data class CubicBezier(val x1: Float, val y1: Float, val x2: Float, val y2: Float) {
    init {
        require(x1 in 0f..1f && x2 in 0f..1f) { "Bézier x values must be in 0..1: $this" }
    }

    /** Progress at time [x] (0..1). Solves x(t) by bisection, which is safe because x(t) never turns back. */
    fun valueAt(x: Float): Float {
        if (x <= 0f) return 0f
        if (x >= 1f) return 1f
        var low = 0.0
        var high = 1.0
        repeat(40) {
            val mid = (low + high) / 2
            if (curve(x1.toDouble(), x2.toDouble(), mid) < x) low = mid else high = mid
        }
        return curve(y1.toDouble(), y2.toDouble(), (low + high) / 2).toFloat()
    }

    private fun curve(a: Double, b: Double, t: Double): Double {
        val u = 1 - t
        return 3 * u * u * t * a + 3 * u * t * t * b + t * t * t
    }

    /** The control points as CSS writes them, e.g. `0.22, 1, 0.36, 1`. */
    fun arguments(decimals: Int = 3, suffix: String = ""): String =
        listOf(x1, y1, x2, y2).joinToString(", ") { formatNumber(it.toDouble(), decimals) + suffix }
}

/** Stiffness range of the playground's slider. */
const val MinStiffness = 50f
const val MaxStiffness = 2000f

/**
 * Stiffness at [fraction] (0..1) of a log-scale slider. Speed goes with √stiffness,
 * so equal steps should multiply stiffness, not add to it.
 */
fun stiffnessAt(fraction: Float): Float =
    MinStiffness * (MaxStiffness / MinStiffness).pow(fraction.coerceIn(0f, 1f))

/** Where [stiffness] sits on the log-scale slider, 0..1. */
fun stiffnessFraction(stiffness: Float): Float =
    (ln(stiffness / MinStiffness) / ln(MaxStiffness / MinStiffness)).coerceIn(0f, 1f)

/**
 * [value] rounded to at most [decimals] places with trailing zeros dropped, always
 * with a `.` decimal point whatever the device locale: 0.8 → "0.8", 380.0 → "380".
 */
fun formatNumber(value: Double, decimals: Int = 3): String {
    require(value.isFinite()) { "Cannot format $value" }
    val text = BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    return if (text == "-0") "0" else text
}

/** [value] with exactly [decimals] places, for read-outs whose width must not jitter: 0.8 → "0.80". */
fun formatFixed(value: Double, decimals: Int): String {
    require(value.isFinite()) { "Cannot format $value" }
    return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toPlainString()
}
