package com.sameerasw.overcast.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.hypot

private const val GRID = 13
private const val FRAMES = 12
private val Signal = Color(0xFFD71921)

/** A 13x13 dot-matrix weather glyph that steps through 12 frames. */
@Composable
internal fun DotWeatherIcon(kind: String, tint: Color, modifier: Modifier, description: String?) {
    val phase = rememberInfiniteTransition(label = "glyph").animateFloat(
        0f, FRAMES.toFloat(), infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "frame",
    )
    // Redraw once per frame step, not on every vsync.
    val frame by remember { derivedStateOf { phase.value.toInt() % FRAMES } }
    val semantics = if (description != null) Modifier.semantics { contentDescription = description } else Modifier
    Canvas(modifier.then(semantics)) {
        val cell = size.minDimension / GRID
        val origin = Offset((size.width - cell * GRID) / 2, (size.height - cell * GRID) / 2)
        for (x in 0 until GRID) for (y in 0 until GRID) {
            val color = dot(kind, x, y, frame, tint) ?: continue
            drawCircle(color, cell * 0.44f, origin + Offset((x + 0.5f) * cell, (y + 0.5f) * cell))
        }
    }
}

private fun disc(x: Int, y: Int, cx: Float, cy: Float, r: Float) = hypot(x - cx, y - cy) <= r

private fun cloud(x: Int, y: Int, dy: Int) =
    disc(x, y - dy, 4f, 7f, 2.5f) || disc(x, y - dy, 7f, 5.5f, 3f) || disc(x, y - dy, 9.5f, 7.5f, 2f) ||
        (x in 4..9 && y - dy in 7..9)

private fun dot(kind: String, x: Int, y: Int, f: Int, tint: Color): Color? {
    val night = "NIGHT" in kind
    val wet = "RAIN" in kind || "DRIZZLE" in kind || "SLEET" in kind || "SHOWER" in kind
    val snow = "SNOW" in kind || "HAIL" in kind || "SLEET" in kind
    val storm = "THUNDER" in kind || "STORM" in kind
    if ("CLEAR" in kind || "SUN" in kind) {
        if (night) {
            if (disc(x, y, 6f, 6f, 4.5f) && !disc(x, y, 8.5f, 4f, 4f)) return tint
            return if (x == 10 && y == 3 && f < 6) Signal else null
        }
        if (disc(x, y, 6f, 6f, 2.6f)) return tint
        val ray = (x == 6 || y == 6 || x == y || x + y == 12) && !disc(x, y, 6f, 6f, 3.5f)
        val reach = if (f < 6) 5.2f else 6.5f
        return if (ray && disc(x, y, 6f, 6f, reach)) tint else null
    }
    if ("FOG" in kind || "MIST" in kind || "HAZE" in kind) {
        val shift = if (y % 4 == 0) f else FRAMES - f
        return if (y in 3..9 step 2 && (x + shift) % 6 < 4) tint else null
    }
    val falling = wet || snow || storm
    // The cloud bobs by one dot.
    if (cloud(x, y, if (falling) -2 else if (f < 6) 0 else -1)) return tint
    if ("PARTLY" in kind && disc(x, y, 10f, 3f, 2f)) return if (night) tint.copy(alpha = 0.5f) else Signal
    if (storm && (x to y) in setOf(7 to 8, 6 to 9, 5 to 10, 6 to 10, 7 to 10, 6 to 11, 5 to 12)) {
        return if (f % 6 < 3) Signal else tint.copy(alpha = 0.25f)
    }
    if (falling && y >= 9 && x in 3..10 step 3) {
        val step = (f + x) % 4
        return if (y - 9 == step) tint else if (!snow && y - 9 == step - 1) tint.copy(alpha = 0.4f) else null
    }
    return null
}
