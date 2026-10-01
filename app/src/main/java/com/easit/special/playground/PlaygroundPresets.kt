package com.easit.special.playground

import com.easit.special.styles.bento.BentoMotion
import com.easit.special.styles.brutal.BrutalMotion
import com.easit.special.styles.clay.ClayMotion
import com.easit.special.styles.glass.GlassMotion
import com.easit.special.styles.kinetic.KineticMotion
import com.easit.special.styles.shader.ShaderMotion

/** A named spring from one of the styles, e.g. "Glass · surface". */
class SpringPreset(val group: String, val name: String, val spring: SpringParams) {
    val label: String get() = "$group · $name"
}

private fun preset(group: String, name: String, damping: Float, stiffness: Float) =
    SpringPreset(group, name, SpringParams(damping, stiffness))

/**
 * Every named spring in the six styles, read straight from their Kotlin tokens, so
 * the playground can never drift from what the lessons actually run.
 */
val SpringPresets: List<SpringPreset> = listOf(
    preset("Glass", "surface", GlassMotion.SurfaceDamping, GlassMotion.SurfaceStiffness),
    preset("Glass", "press", GlassMotion.PressDamping, GlassMotion.PressStiffness),
    preset("Glass", "indicator", GlassMotion.IndicatorDamping, GlassMotion.IndicatorStiffness),
    preset("Brutal", "drop", BrutalMotion.DropDamping, BrutalMotion.DropStiffness),
    preset("Brutal", "press", BrutalMotion.PressDamping, BrutalMotion.PressStiffness),
    preset("Brutal", "pop", BrutalMotion.PopDamping, BrutalMotion.PopStiffness),
    preset("Kinetic", "rise", KineticMotion.RiseDamping, KineticMotion.RiseStiffness),
    preset("Kinetic", "roll", KineticMotion.RollDamping, KineticMotion.RollStiffness),
    preset("Kinetic", "emphasis", KineticMotion.EmphasisDamping, KineticMotion.EmphasisStiffness),
    preset("Kinetic", "press", KineticMotion.PressDamping, KineticMotion.PressStiffness),
    preset("Aurora", "emerge", ShaderMotion.EmergeDamping, ShaderMotion.EmergeStiffness),
    preset("Aurora", "tilt", ShaderMotion.TiltDamping, ShaderMotion.TiltStiffness),
    preset("Aurora", "press", ShaderMotion.PressDamping, ShaderMotion.PressStiffness),
    preset("Clay", "squash", ClayMotion.SquashDamping, ClayMotion.SquashStiffness),
    preset("Clay", "jelly", ClayMotion.JellyDamping, ClayMotion.JellyStiffness),
    preset("Clay", "knob", ClayMotion.KnobDamping, ClayMotion.KnobStiffness),
    preset("Clay", "dough", ClayMotion.DoughDamping, ClayMotion.DoughStiffness),
    preset("Bento", "place", BentoMotion.PlaceDamping, BentoMotion.PlaceStiffness),
    preset("Bento", "press", BentoMotion.PressDamping, BentoMotion.PressStiffness),
)

/** A named cubic-bézier tween with the duration it is meant to run for. */
class EasingPreset(val group: String, val name: String, val bezier: CubicBezier, val durationMillis: Int) {
    val label: String get() = "$group · $name"
}

private fun easing(group: String, name: String, durationMillis: Int, x1: Float, y1: Float, x2: Float, y2: Float) =
    EasingPreset(group, name, CubicBezier(x1, y1, x2, y2), durationMillis)

val EasingPresets: List<EasingPreset> = listOf(
    // Material 3 motion tokens. M3's full "emphasized" curve is a two-part path no
    // single bézier can draw; on a single bézier it is the same as "standard".
    easing("Material", "standard", 300, 0.2f, 0f, 0f, 1f),
    easing("Material", "emph. decelerate", 400, 0.05f, 0.7f, 0.1f, 1f),
    easing("Material", "emph. accelerate", 200, 0.3f, 0f, 0.8f, 0.15f),
    easing("Material", "legacy", 300, 0.4f, 0f, 0.2f, 1f),
    easing("Material", "linear", 300, 0f, 0f, 1f, 1f),

    // The styles' tween approximations of their springs, copied from each bundle's
    // motion.json: bundles/<style>/motion.json → springs.<name>.approximation
    // (cubicBezier + durationMs), plus the few motions that are tweens there already
    // (kinetic entrance.rule, aurora ripple, bento live). MotionMathTest fails if they drift.
    easing("Glass", "surface", 420, 0.22f, 1f, 0.36f, 1f),
    easing("Glass", "press", 260, 0.34f, 1.56f, 0.64f, 1f),
    easing("Glass", "indicator", 360, 0.3f, 1.3f, 0.5f, 1f),
    easing("Brutal", "drop", 380, 0.34f, 1.8f, 0.6f, 1f),
    easing("Brutal", "press", 140, 0.3f, 1.6f, 0.6f, 1f),
    easing("Brutal", "pop", 300, 0.3f, 2f, 0.5f, 1f),
    easing("Kinetic", "rise", 340, 0.55f, 1.1f, 0.2f, 1f),
    easing("Kinetic", "roll", 290, 0.4f, 0.55f, 0.2f, 1f),
    easing("Kinetic", "emphasis", 260, 0.55f, 1.45f, 0.5f, 1f),
    easing("Kinetic", "press", 190, 0.55f, 1.2f, 0.25f, 1f),
    easing("Kinetic", "rule", 560, 0.2f, 0f, 0f, 1f),
    easing("Aurora", "emerge", 460, 0.22f, 1f, 0.36f, 1f),
    easing("Aurora", "tilt", 640, 0.34f, 1.56f, 0.64f, 1f),
    easing("Aurora", "press", 210, 0.3f, 1.4f, 0.6f, 1f),
    easing("Aurora", "ripple", 900, 0f, 0f, 0.2f, 1f),
    easing("Clay", "squash", 324, 0.3f, 1.25f, 0.5f, 1f),
    easing("Clay", "jelly", 1071, 0.3f, 1.9f, 0.45f, 0.85f),
    easing("Clay", "knob", 617, 0.3f, 1.55f, 0.5f, 1f),
    easing("Clay", "dough", 970, 0.3f, 1.6f, 0.5f, 1f),
    easing("Bento", "place", 435, 0.25f, 1.1f, 0.35f, 1f),
    easing("Bento", "press", 340, 0.3f, 1.5f, 0.5f, 1f),
    easing("Bento", "live", 900, 0.2f, 0f, 0f, 1f),
)

/** Groups in first-seen order, for laying presets out one row per style. */
fun <T> List<T>.groupedInOrder(group: (T) -> String): List<Pair<String, List<T>>> =
    groupBy(group).toList()
