package com.easit.special.testing

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import org.json.JSONObject
import org.junit.Assert.assertEquals
import java.io.File

/** Reads a bundle's tokens.json / motion.json so tests can check the app against them. */
class DesignTokens(bundleId: String) {

    private val bundle = File(System.getProperty("special.repoRoot") ?: "..", "bundles/$bundleId")
    val tokens = JSONObject(File(bundle, "tokens.json").readText())
    val motion = JSONObject(File(bundle, "motion.json").readText())

    fun token(path: String): JSONObject =
        path.split('.').fold(tokens) { node, key -> node.getJSONObject(key) }

    fun number(path: String): Double {
        val value = token(path).get("\$value")
        return if (value is JSONObject) value.getDouble("value") else (value as Number).toDouble()
    }

    fun assertColor(path: String, actual: Color) {
        val value = token(path).getJSONObject("\$value")
        val hex = value.getString("hex").removePrefix("#")
        val expected = Color((0xFF000000 or hex.toLong(16)).toInt())
        assertEquals("$path rgb", expected.toArgb(), actual.copy(alpha = 1f).toArgb())
        assertEquals("$path alpha", value.getDouble("alpha").toFloat(), actual.alpha, 0.005f)
    }

    fun assertDp(path: String, actual: Dp) = assertEquals(path, number(path), actual.value.toDouble(), 0.001)

    fun assertNumber(path: String, actual: Float) = assertEquals(path, number(path), actual.toDouble(), 0.001)

    fun assertType(name: String, style: TextStyle) {
        val value = token("type.$name").getJSONObject("\$value")
        assertEquals("$name size", value.getJSONObject("fontSize").getDouble("value"), style.fontSize.value.toDouble(), 0.001)
        assertEquals("$name line height", value.getDouble("lineHeight"), style.lineHeight.value.toDouble(), 0.001)
        assertEquals("$name weight", value.getInt("fontWeight"), style.fontWeight?.weight)
        val tracking = style.letterSpacing.value.let { if (it.isNaN()) 0.0 else it.toDouble() }
        assertEquals("$name tracking", value.getJSONObject("letterSpacing").getDouble("value"), tracking, 0.001)
    }

    fun assertSpring(name: String, damping: Float, stiffness: Float) {
        val spring = motion.getJSONObject("springs").getJSONObject(name)
        assertEquals("$name damping", spring.getDouble("dampingRatio"), damping.toDouble(), 0.001)
        assertEquals("$name stiffness", spring.getDouble("stiffness"), stiffness.toDouble(), 0.001)
    }
}
