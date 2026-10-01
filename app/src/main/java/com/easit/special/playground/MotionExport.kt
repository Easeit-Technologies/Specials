package com.easit.special.playground

/*
 * Copy-ready code for the motion being tuned, one snippet per platform. Pure
 * strings, so the tests can read exactly what a designer will paste.
 */

enum class ExportPlatform(val label: String) {
    Compose("Jetpack Compose"),
    Css("CSS"),
    SwiftUi("SwiftUI"),
    Flutter("Flutter"),
}

/** [spring] written for [platform]. */
fun springCode(platform: ExportPlatform, spring: SpringParams): String {
    val damping = formatNumber(spring.dampingRatio.toDouble())
    val stiffness = formatNumber(spring.stiffness.toDouble())
    return when (platform) {
        ExportPlatform.Compose -> """
            |val spec = spring<Float>(
            |    dampingRatio = ${damping}f,
            |    stiffness = ${stiffness}f,
            |)
        """.trimMargin()

        ExportPlatform.Css -> {
            val linear = spring.cssLinear()
            """
            |/* Spring: damping ratio $damping, stiffness $stiffness, mass 1.
            |   CSS has no springs, so linear() replays the real one in ${linear.stops.size} stops. */
            |:root {
            |  --spring-duration: ${linear.durationMillis}ms;
            |  --spring-easing: ${cssLinearFunction(linear)};
            |}
            |
            |.target {
            |  transition: transform var(--spring-duration) var(--spring-easing);
            |}
            """.trimMargin()
        }

        ExportPlatform.SwiftUi -> """
            |// response = 2π / √stiffness (mass 1); dampingFraction = damping ratio
            |withAnimation(.spring(response: ${formatNumber(spring.response)}, dampingFraction: $damping)) {
            |    isOn.toggle()
            |}
        """.trimMargin()

        ExportPlatform.Flutter -> """
            |final spring = SpringDescription.withDampingRatio(
            |  mass: 1.0,
            |  stiffness: ${dartDouble(spring.stiffness.toDouble())},
            |  ratio: ${dartDouble(spring.dampingRatio.toDouble())},
            |);
            |controller.animateWith(SpringSimulation(spring, 0.0, 1.0, 0.0));
        """.trimMargin()
    }
}

/** A cubic-bézier tween of [durationMillis] written for [platform]. */
fun easingCode(platform: ExportPlatform, bezier: CubicBezier, durationMillis: Int): String = when (platform) {
    ExportPlatform.Compose -> """
        |val spec = tween<Float>(
        |    durationMillis = $durationMillis,
        |    easing = CubicBezierEasing(${bezier.arguments(suffix = "f")}),
        |)
    """.trimMargin()

    ExportPlatform.Css -> """
        |:root {
        |  --ease-duration: ${durationMillis}ms;
        |  --ease: cubic-bezier(${bezier.arguments()});
        |}
        |
        |.target {
        |  transition: transform var(--ease-duration) var(--ease);
        |}
    """.trimMargin()

    ExportPlatform.SwiftUi -> """
        |withAnimation(.timingCurve(${bezier.arguments()}, duration: ${formatNumber(durationMillis / 1000.0)})) {
        |    isOn.toggle()
        |}
    """.trimMargin()

    ExportPlatform.Flutter -> {
        val points = listOf(bezier.x1, bezier.y1, bezier.x2, bezier.y2).joinToString(", ") { dartDouble(it.toDouble()) }
        """
        |const curve = Cubic($points);
        |const duration = Duration(milliseconds: $durationMillis);
        """.trimMargin()
    }
}

/** `linear(0, 0.083, …, 1)`, wrapped a few stops per line so it reads on a phone. */
fun cssLinearFunction(linear: CssLinear, perLine: Int = 6): String {
    val lines = linear.stops.chunked(perLine) { chunk -> chunk.joinToString(", ") { formatNumber(it.value) } }
    return lines.joinToString(",\n    ", prefix = "linear(\n    ", postfix = "\n  )")
}

/** Dart wants doubles to look like doubles: 380 → "380.0". */
private fun dartDouble(value: Double): String = formatNumber(value).let { if ('.' in it) it else "$it.0" }
