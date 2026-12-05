package com.codepotro.borno.feature.ime.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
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
    val seed: Int = 0,
    val keyBorder: String = KiebordPreferences.CHAOS_BORDER_NONE,
    val contrast: Int = 40,
    val vibrance: Int = 60,
    val rotationStyle: String = KiebordPreferences.CHAOS_ROTATION_UNIQUE,
    val includeSpace: Boolean = false,
    val includeHints: Boolean = true,
    val rotateBottomRow: Boolean = false,
    val spaceBorder: Boolean = true
) {
    companion object {
        fun from(prefs: KiebordPreferences) = ChaosConfig(
            enabled = prefs.chaosMode,
            maxRotationDeg = prefs.chaosMaxRotation,
            paletteId = prefs.chaosPalette,
            background = prefs.chaosBackground,
            keyColors = prefs.chaosKeyColors,
            seed = prefs.chaosSeed,
            keyBorder = prefs.chaosKeyBorder,
            contrast = prefs.chaosContrast,
            vibrance = prefs.chaosVibrance,
            rotationStyle = prefs.chaosRotationStyle,
            includeSpace = prefs.chaosIncludeSpace,
            includeHints = prefs.chaosIncludeHints,
            rotateBottomRow = prefs.chaosRotateBottomRow,
            spaceBorder = prefs.chaosSpaceBorder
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

    private fun c(vararg hex: Long): List<Color> = hex.map { Color(it) }

    val palettes: List<ChaosPalette> = listOf(
        ChaosPalette(KiebordPreferences.CHAOS_PALETTE_CLASSIC, "Classic",
            c(0xFFFF1744, 0xFFFFEA00, 0xFF2979FF) + THEME_COLOR),
        ChaosPalette(KiebordPreferences.CHAOS_PALETTE_RAINBOW, "Rainbow",
            c(0xFFFF1744, 0xFFFF9100, 0xFFFFEA00, 0xFF00E676, 0xFF00E5FF, 0xFF2979FF, 0xFFD500F9, 0xFFF50057)),
        ChaosPalette(KiebordPreferences.CHAOS_PALETTE_NEON, "Neon",
            c(0xFFFF00FF, 0xFF00FFFF, 0xFF39FF14, 0xFFFFFF00, 0xFFFF3131, 0xFFFF6EC7, 0xFF7DF9FF, 0xFFBC13FE)),
        ChaosPalette("candy", "Candy",
            c(0xFFFF4FA3, 0xFFFF7AE0, 0xFFB36BFF, 0xFF5CC8FF, 0xFF3DF2C2, 0xFFFFD23F)),
        ChaosPalette("sunset", "Sunset",
            c(0xFFFF2E63, 0xFFFF6B35, 0xFFFFA62B, 0xFFFFD000, 0xFFE040FB, 0xFFFF4081)),
        ChaosPalette("ocean", "Ocean",
            c(0xFF00B4FF, 0xFF00E5FF, 0xFF1DE9B6, 0xFF2962FF, 0xFF64FFDA, 0xFF40C4FF)),
        ChaosPalette("forest", "Forest",
            c(0xFF00E676, 0xFF76FF03, 0xFFC6FF00, 0xFF1DE9B6, 0xFFFFD600, 0xFF00C853)),
        ChaosPalette("fire", "Fire",
            c(0xFFFF1744, 0xFFFF3D00, 0xFFFF6D00, 0xFFFF9100, 0xFFFFC400, 0xFFFFEA00)),
        ChaosPalette("ice", "Ice",
            c(0xFFE0F7FF, 0xFF80D8FF, 0xFF40C4FF, 0xFF84FFFF, 0xFFB388FF, 0xFFFFFFFF)),
        ChaosPalette("cyberpunk", "Cyberpunk",
            c(0xFFFCEE0A, 0xFF00F0FF, 0xFFFF003C, 0xFFB026FF, 0xFF00FF9F)),
        ChaosPalette("galaxy", "Galaxy",
            c(0xFF7C4DFF, 0xFFE040FB, 0xFF536DFE, 0xFF18FFFF, 0xFFFF80AB, 0xFFB388FF)),
        ChaosPalette("retro", "Retro",
            c(0xFFFF6F61, 0xFFFFB400, 0xFF00A6A6, 0xFFF25F5C, 0xFF6A4C93, 0xFF8AC926)),
        ChaosPalette("gold", "Gold & Silver",
            c(0xFFFFD700, 0xFFFFC107, 0xFFE6BE8A, 0xFFC0C0C0, 0xFFE5E4E2)),
        ChaosPalette("bangladesh", "Bangladesh",
            c(0xFF00C853, 0xFFFF1744, 0xFF00E676, 0xFFFF5252)),
        ChaosPalette(KiebordPreferences.CHAOS_PALETTE_PASTEL, "Pastel",
            c(0xFFFFADAD, 0xFFFFD6A5, 0xFFFDFFB6, 0xFFCAFFBF, 0xFF9BF6FF, 0xFFA0C4FF, 0xFFBDB2FF, 0xFFFFC6FF)),
        ChaosPalette(KiebordPreferences.CHAOS_PALETTE_MONO, "Mono (tilt only)",
            listOf(THEME_COLOR))
    )

    /** Colors offered when picking a color for one key. */
    val pickerColors: List<Color> = listOf(
        Color(0xFFFFFFFF), Color(0xFF000000), Color(0xFF9E9E9E), Color(0xFF795548),
        Color(0xFFFF1744), Color(0xFFF50057), Color(0xFFFF4FA3), Color(0xFFFF00FF),
        Color(0xFFD500F9), Color(0xFF7C4DFF), Color(0xFF3D5AFE), Color(0xFF2979FF),
        Color(0xFF00B0FF), Color(0xFF00FFFF), Color(0xFF00E5FF), Color(0xFF1DE9B6),
        Color(0xFF00E676), Color(0xFF39FF14), Color(0xFFC6FF00), Color(0xFFFFEA00),
        Color(0xFFFFC400), Color(0xFFFF9100), Color(0xFFFF3D00), Color(0xFFFF3131)
    )

    fun paletteFor(id: String): ChaosPalette = palettes.firstOrNull { it.id == id } ?: palettes.first()

    /** The space bar keeps its normal look unless the user includes it. */
    fun appliesTo(key: KeyDef): Boolean = key.type != KeyType.SPACE || config.includeSpace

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

    private const val GOLDEN_RATIO_FRACTION = 0.6180339887498949

    /**
     * A rotation between -max and +max degrees (max goes up to 360).
     *
     * "Unique" style spreads keys with the golden ratio, so no two keys in a layout share an
     * angle. "Random" style picks each angle independently (neighbours can look alike).
     */
    fun rotation(key: KeyDef, rowIndex: Int, keyIndex: Int, salt: Int = 0): Float {
        val max = config.maxRotationDeg.coerceIn(0, 360).toFloat()
        if (max == 0f) return 0f
        val fraction = if (config.rotationStyle == KiebordPreferences.CHAOS_ROTATION_RANDOM) {
            (abs(seed(key, rowIndex, keyIndex, salt + 7) % 10_000)) / 10_000.0
        } else {
            val slot = rowIndex * 40 + keyIndex + 1 + salt * 7
            val offset = (abs(config.seed) % 10_000) / 10_000.0
            (slot * GOLDEN_RATIO_FRACTION + offset) % 1.0
        }
        return ((fraction * 2.0 - 1.0) * max).toFloat()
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
        val base = if (picked == THEME_COLOR) themeForeground else applyVibrance(picked, background)
        return readable(base, background, minContrast())
    }

    /** Contrast setting (0-100) as a WCAG contrast ratio: 0 = off, 40 ≈ 2.2, 100 = 7 (max). */
    fun minContrast(contrast: Int = config.contrast): Float {
        val c = contrast.coerceIn(0, 100)
        return if (c <= 50) 1f + c / 50f * 1.5f else 2.5f + (c - 50) / 50f * 4.5f
    }

    /**
     * Vibrance setting (0-100): below 50 mutes colors, 50 keeps the palette as is, above 50
     * makes colors more saturated and (on dark backgrounds) brighter.
     */
    private fun applyVibrance(color: Color, background: Color): Color {
        val v = config.vibrance.coerceIn(0, 100)
        if (v == 50) return color
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        if (v < 50) {
            hsv[1] *= v / 50f
        } else {
            val boost = (v - 50) / 50f
            hsv[1] = (hsv[1] + (1f - hsv[1]) * boost).coerceIn(0f, 1f)
            if (background.alpha < 0.1f || ThemeColorUtils.isColorDark(background)) {
                hsv[2] = (hsv[2] + (1f - hsv[2]) * boost).coerceIn(0f, 1f)
            }
        }
        return Color(android.graphics.Color.HSVToColor((color.alpha * 255).toInt(), hsv))
    }

    private fun readable(color: Color, background: Color, minContrast: Float): Color {
        if (background.alpha < 0.1f || minContrast <= 1f) return color
        if (ThemeColorUtils.contrastRatio(color, background) >= minContrast) return color
        val target = if (ThemeColorUtils.isColorDark(background)) Color.White else Color.Black
        var fraction = 0.1f
        while (fraction <= 1f) {
            val adjusted = lerp(color, target, fraction)
            if (ThemeColorUtils.contrastRatio(adjusted, background) >= minContrast) return adjusted
            fraction += 0.1f
        }
        return target
    }

    /** Extra outline drawn around keys in Chaos Mode, or null for none. */
    fun borderColor(chaosColor: Color?, themeForeground: Color, background: Color): Color? {
        return when (config.keyBorder) {
            KiebordPreferences.CHAOS_BORDER_OUTLINE, KiebordPreferences.CHAOS_BORDER_BOXES ->
                if (ThemeColorUtils.isColorDark(background)) Color(0x59FFFFFF) else Color(0x40000000)
            KiebordPreferences.CHAOS_BORDER_COLORED -> (chaosColor ?: themeForeground).copy(alpha = 0.85f)
            else -> null
        }
    }

    /** Key tile fill for the "boxes" border style, or null to keep the normal background. */
    fun boxFill(background: Color): Color? {
        if (config.keyBorder != KiebordPreferences.CHAOS_BORDER_BOXES) return null
        return if (ThemeColorUtils.isColorDark(background)) Color(0xFF161616) else Color(0xFFF1F1F1)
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
