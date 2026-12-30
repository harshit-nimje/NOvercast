package com.sameerasw.overcast.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.hypot

private const val GRID = 13
private const val FRAMES = 12
private val Signal = Color(0xFFD71921)

/** A 13x13 dot-matrix weather glyph that steps through 12 frames. */
@Composable
internal fun DotWeatherIcon(kind: String, tint: Color, modifier: Modifier, description: String?) {
    // Plays once when it appears or changes, and again when touched. It rests otherwise.
    var taps by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(kind, taps) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
    }
    val step by remember { derivedStateOf { (progress.value * FRAMES * 2).toInt() } }
    val touch = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            taps++
        }
    }
    val semantics = if (description != null) Modifier.semantics { contentDescription = description } else Modifier
    Canvas(modifier.then(semantics).then(touch)) {
        val frame = step % FRAMES
        // Dots assemble diagonally on the first appearance only.
        val reveal = if (taps == 0) step * 2 else GRID * 2
        val cell = size.minDimension / GRID
        val origin = Offset((size.width - cell * GRID) / 2, (size.height - cell * GRID) / 2)
        for (x in 0 until GRID) for (y in 0 until GRID) {
            if (x + y > reveal) continue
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
            return if (x == 10 && y == 3) tint else null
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
    if ("PARTLY" in kind && disc(x, y, 10f, 3f, 2f)) return tint.copy(alpha = if (night) 0.4f else 0.6f)
    if (storm && (x to y) in setOf(7 to 8, 6 to 9, 5 to 10, 6 to 10, 7 to 10, 6 to 11, 5 to 12)) {
        return if (f % 6 < 3) Signal else tint.copy(alpha = 0.25f)
    }
    if (falling && y >= 9 && x in 3..10 step 3) {
        val step = (f + x) % 4
        return if (y - 9 == step) tint else if (!snow && y - 9 == step - 1) tint.copy(alpha = 0.4f) else null
    }
    return null
}
