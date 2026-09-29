package com.easit.special.core.lesson

/** Every style lesson has the same three ways in, each drawn in that style's own language. */
enum class LessonTab(val label: String) { Tune("Tune"), Anatomy("Anatomy"), Motion("Motion") }

/** Playback speeds offered for slow motion. */
val LessonSpeeds = listOf(0.1f, 0.25f, 0.5f, 1f)

fun speedLabel(speed: Float): String = if (speed == 1f) "1×" else "$speed×"
