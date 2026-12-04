package com.codepotro.borno.feature.ime.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.codepotro.borno.common.model.KeyDef
import com.codepotro.borno.common.model.KeyType
import com.codepotro.borno.theme.ThemeColorUtils
import kotlin.math.abs

/**
 * Chaos Mode: every key label gets a random color and a random tilt.
 *
 * The randomness is seeded from the key itself (its position and label), so each key keeps
 * the same look while you type, and a different layout or language gets a different mix.
 */
object ChaosMode {
    /** Set from the user's preferences by the IME service. Compose recomposes when it changes. */
    var enabled by mutableStateOf(false)

    private const val MAX_ROTATION_DEG = 35f

    private val palette = listOf(
        Color(0xFFE53935), // red
        Color(0xFFFDD835), // yellow
        Color(0xFF1E88E5), // blue
        Color.Unspecified  // theme's own key color (white on dark themes, dark on light themes)
    )

    /** The space bar keeps its normal look. */
    fun appliesTo(key: KeyDef): Boolean = key.type != KeyType.SPACE

    private fun seed(key: KeyDef, rowIndex: Int, keyIndex: Int, salt: Int): Int {
        var h = 17
        h = h * 31 + rowIndex
        h = h * 31 + keyIndex
        h = h * 31 + key.label.hashCode()
        h = h * 31 + key.type.ordinal
        h = h * 31 + salt
        // Mix bits so neighbouring keys don't get similar values
        h = h xor (h ushr 16)
        h *= -0x7a143595
        h = h xor (h ushr 13)
        h *= -0x3d4d51cb
        h = h xor (h ushr 16)
        return h
    }

    /** A rotation between -35° and +35°. */
    fun rotation(key: KeyDef, rowIndex: Int, keyIndex: Int, salt: Int = 0): Float {
        val fraction = (abs(seed(key, rowIndex, keyIndex, salt + 7) % 10_000)) / 10_000f
        return (fraction * 2f - 1f) * MAX_ROTATION_DEG
    }

    /** A random palette color, kept readable against the key background. */
    fun color(
        key: KeyDef,
        rowIndex: Int,
        keyIndex: Int,
        themeForeground: Color,
        background: Color,
        salt: Int = 0
    ): Color {
        val picked = palette[abs(seed(key, rowIndex, keyIndex, salt) % palette.size)]
        val base = if (picked == Color.Unspecified) themeForeground else picked
        return ThemeColorUtils.ensureContrast(foreground = base, background = background, minContrast = 1.8f)
    }
}
