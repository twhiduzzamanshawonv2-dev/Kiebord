package com.codepotro.borno.feature.ime.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.codepotro.borno.common.model.KeyDef
import com.codepotro.borno.common.model.KeyType
import com.codepotro.borno.data.prefs.KiebordPreferences
import com.codepotro.borno.theme.KeyboardColorScheme
import com.codepotro.borno.theme.ThemeColorUtils
import kotlin.math.abs

/** Everything Chaos Mode needs to draw a key. */
data class ChaosConfig(
    val enabled: Boolean = false,
    val maxRotationDeg: Int = 35,
    val paletteId: String = KiebordPreferences.CHAOS_PALETTE_CLASSIC,
    val background: String = KiebordPreferences.CHAOS_BG_THEME,
    val keyColors: Map<String, Int> = emptyMap(),
    val seed: Int = 0
) {
    companion object {
        fun from(prefs: KiebordPreferences) = ChaosConfig(
            enabled = prefs.chaosMode,
            maxRotationDeg = prefs.chaosMaxRotation,
            paletteId = prefs.chaosPalette,
            background = prefs.chaosBackground,
            keyColors = prefs.chaosKeyColors,
            seed = prefs.chaosSeed
        )
    }
}

/** A named color set the user can pick in settings. */
data class ChaosPalette(val id: String, val name: String, val colors: List<Color>)

/**
 * Chaos Mode: every key label gets a random color and a random tilt.
 *
 * The randomness is seeded from the key itself (its position and label) plus a shuffle seed,
 * so each key keeps the same look while you type. "Shuffle" in settings changes the seed.
 */
object ChaosMode {
    /** Set from the user's preferences by the IME service and the settings app. */
    var config by mutableStateOf(ChaosConfig())

    val enabled: Boolean get() = config.enabled

    /** Stands for "the theme's own key color" inside a palette. */
    private val THEME_COLOR = Color.Unspecified

    val palettes: List<ChaosPalette> = listOf(
        ChaosPalette(
            KiebordPreferences.CHAOS_PALETTE_CLASSIC, "Classic",
            listOf(Color(0xFFE53935), Color(0xFFFDD835), Color(0xFF1E88E5), THEME_COLOR)
        ),
        ChaosPalette(
            KiebordPreferences.CHAOS_PALETTE_RAINBOW, "Rainbow",
            listOf(
                Color(0xFFE53935), Color(0xFFFB8C00), Color(0xFFFDD835), Color(0xFF43A047),
                Color(0xFF00ACC1), Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFD81B60)
            )
        ),
        ChaosPalette(
            KiebordPreferences.CHAOS_PALETTE_NEON, "Neon",
            listOf(
                Color(0xFFFF00FF), Color(0xFF00FFFF), Color(0xFF39FF14),
                Color(0xFFFFFF00), Color(0xFFFF3131), Color(0xFFFF6EC7)
            )
        ),
        ChaosPalette(
            KiebordPreferences.CHAOS_PALETTE_PASTEL, "Pastel",
            listOf(
                Color(0xFFFFADAD), Color(0xFFFFD6A5), Color(0xFFFDFFB6), Color(0xFFCAFFBF),
                Color(0xFF9BF6FF), Color(0xFFA0C4FF), Color(0xFFBDB2FF), Color(0xFFFFC6FF)
            )
        ),
        ChaosPalette(
            KiebordPreferences.CHAOS_PALETTE_MONO, "Mono (tilt only)",
            listOf(THEME_COLOR)
        )
    )

    /** Colors offered when picking a color for one key. */
    val pickerColors: List<Color> = listOf(
        Color(0xFFFFFFFF), Color(0xFF000000), Color(0xFF9E9E9E), Color(0xFF795548),
        Color(0xFFE53935), Color(0xFFD81B60), Color(0xFFFF6EC7), Color(0xFFFF00FF),
        Color(0xFF8E24AA), Color(0xFF5E35B1), Color(0xFF3949AB), Color(0xFF1E88E5),
        Color(0xFF03A9F4), Color(0xFF00FFFF), Color(0xFF00ACC1), Color(0xFF00897B),
        Color(0xFF43A047), Color(0xFF39FF14), Color(0xFFC0CA33), Color(0xFFFDD835),
        Color(0xFFFFB300), Color(0xFFFB8C00), Color(0xFFF4511E), Color(0xFFFF3131)
    )

    fun paletteFor(id: String): ChaosPalette = palettes.firstOrNull { it.id == id } ?: palettes.first()

    /** The space bar keeps its normal look. */
    fun appliesTo(key: KeyDef): Boolean = key.type != KeyType.SPACE

    /** Stable id used to store a custom color for a key. Shifted and unshifted share one id. */
    fun keyId(key: KeyDef): String = key.label.ifBlank { key.type.name }

    private fun seed(key: KeyDef, rowIndex: Int, keyIndex: Int, salt: Int): Int {
        var h = 17
        h = h * 31 + rowIndex
        h = h * 31 + keyIndex
        h = h * 31 + key.label.hashCode()
        h = h * 31 + key.type.ordinal
        h = h * 31 + salt
        h = h * 31 + config.seed
        // Mix bits so neighbouring keys don't get similar values
        h = h xor (h ushr 16)
        h *= -0x7a143595
        h = h xor (h ushr 13)
        h *= -0x3d4d51cb
        h = h xor (h ushr 16)
        return h
    }

    /** A rotation between -max and +max degrees. */
    fun rotation(key: KeyDef, rowIndex: Int, keyIndex: Int, salt: Int = 0): Float {
        val max = config.maxRotationDeg.coerceIn(0, 180).toFloat()
        if (max == 0f) return 0f
        val fraction = (abs(seed(key, rowIndex, keyIndex, salt + 7) % 10_000)) / 10_000f
        return (fraction * 2f - 1f) * max
    }

    /**
     * The key's color: the user's own color for this key if they set one, otherwise a random
     * palette color, nudged lighter or darker until it is readable on the key background.
     */
    fun color(
        key: KeyDef,
        rowIndex: Int,
        keyIndex: Int,
        themeForeground: Color,
        background: Color,
        salt: Int = 0
    ): Color {
        if (salt == 0) {
            config.keyColors[keyId(key)]?.let { return Color(it) }
        }
        val colors = paletteFor(config.paletteId).colors
        val picked = colors[abs(seed(key, rowIndex, keyIndex, salt) % colors.size)]
        val base = if (picked == THEME_COLOR) themeForeground else picked
        return readable(base, background)
    }

    private fun readable(color: Color, background: Color): Color {
        if (background.alpha < 0.1f) return color
        if (ThemeColorUtils.contrastRatio(color, background) >= 2.2f) return color
        val target = if (ThemeColorUtils.isColorDark(background)) Color.White else Color.Black
        var fraction = 0.15f
        while (fraction <= 1f) {
            val adjusted = lerp(color, target, fraction)
            if (ThemeColorUtils.contrastRatio(adjusted, background) >= 2.2f) return adjusted
            fraction += 0.15f
        }
        return target
    }

    private val chaosWhite = KeyboardColorScheme(
        containerBackground = Color(0xFFFFFFFF),
        keyBackground = Color(0xFFFFFFFF),
        keyForeground = Color(0xFF000000),
        keyBorder = Color(0x00000000),
        keyShadow = Color(0x00000000),
        actionKeyBackground = Color(0xFFFFFFFF),
        actionKeyForeground = Color(0xFF000000),
        shiftActiveColor = Color(0xFF1973EA),
        accentColor = Color(0xFF1973EA),
        moreKeysBackground = Color(0xFFF1F1F1),
        guidelineColor = Color(0xFF1973EA),
        suggestionBackground = Color(0xFFFFFFFF),
        suggestionForeground = Color(0xB3000000),
        keyPressedBackground = Color(0xFFE6E6E6),
        keyPressedForeground = Color(0xFF000000),
        accentForeground = Color(0xFFFFFFFF)
    )

    private val chaosAmoled = KeyboardColorScheme(
        containerBackground = Color(0xFF000000),
        keyBackground = Color(0xFF000000),
        keyForeground = Color(0xFFFFFFFF),
        keyBorder = Color(0x00000000),
        keyShadow = Color(0x00000000),
        actionKeyBackground = Color(0xFF000000),
        actionKeyForeground = Color(0xFFFFFFFF),
        shiftActiveColor = Color(0xFFA8C7FA),
        accentColor = Color(0xFFA8C7FA),
        moreKeysBackground = Color(0xFF1C1C1E),
        guidelineColor = Color(0xFFA8C7FA),
        suggestionBackground = Color(0xFF000000),
        suggestionForeground = Color(0xFFFFFFFF),
        keyPressedBackground = Color(0xFF262626),
        keyPressedForeground = Color(0xFFFFFFFF),
        accentForeground = Color(0xFF04294E)
    )

    /** Swaps the keyboard theme for Chaos White / Chaos AMOLED when the user picked one. */
    fun applyBackground(scheme: KeyboardColorScheme, prefs: KiebordPreferences): KeyboardColorScheme {
        if (!prefs.chaosMode) return scheme
        return when (prefs.chaosBackground) {
            KiebordPreferences.CHAOS_BG_WHITE -> chaosWhite.copy(fontPath = scheme.fontPath ?: scheme.themeSpec?.fontPath)
            KiebordPreferences.CHAOS_BG_AMOLED -> chaosAmoled.copy(fontPath = scheme.fontPath ?: scheme.themeSpec?.fontPath)
            else -> scheme
        }
    }
}
