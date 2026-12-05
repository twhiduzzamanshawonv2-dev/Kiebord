package com.codepotro.borno.feature.ime.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.codepotro.borno.feature.ime.R

/** A font the user can choose for key labels. [family] null means "use the theme's font". */
data class KeyFontOption(val id: String, val name: String, val family: FontFamily?)

/**
 * User-chosen boldness of key labels. Set from preferences by the IME service and the
 * settings app. 500 (Medium) is Kiebord's original look.
 */
object KeyLabelStyle {
    var weight by mutableIntStateOf(500)

    /** Key label size in percent (100 = Kiebord's normal size). */
    var sizePercent by mutableIntStateOf(100)

    /** Size of the small hint symbols in key corners, in percent. */
    var hintSizePercent by mutableIntStateOf(100)

    val sizeScale: Float get() = sizePercent.coerceIn(50, 200) / 100f
    val hintSizeScale: Float get() = hintSizePercent.coerceIn(50, 200) / 100f

    /** Outline around the space bar, independent of every other key border (normal and Chaos Mode). */
    var spaceBarBorder by mutableStateOf(false)

    fun spaceBarBorderColor(background: androidx.compose.ui.graphics.Color): androidx.compose.ui.graphics.Color =
        if (background.luminance() < 0.5f) androidx.compose.ui.graphics.Color(0x73FFFFFF)
        else androidx.compose.ui.graphics.Color(0x59000000)

    /** Chosen font ids for English (Latin) and Bangla key labels. */
    var englishFontId by mutableStateOf(DEFAULT_FONT)
    var banglaFontId by mutableStateOf(DEFAULT_FONT)

    const val DEFAULT_FONT = "default"

    val englishFonts: List<KeyFontOption> = listOf(
        KeyFontOption(DEFAULT_FONT, "Theme Default", null),
        KeyFontOption("sans", "System Sans", FontFamily.SansSerif),
        KeyFontOption("serif", "System Serif", FontFamily.Serif),
        KeyFontOption("mono", "Monospace", FontFamily.Monospace),
        KeyFontOption("cursive", "System Cursive", FontFamily.Cursive),
        KeyFontOption("nothing", "Nothing Dot (round dots)", dotoFamily(rounded = true)),
        KeyFontOption("nothing_square", "Nothing Dot (square dots)", dotoFamily(rounded = false)),
        KeyFontOption("poppins", "Poppins", FontFamily(Font(R.font.font_en_poppins))),
        KeyFontOption("orbitron", "Orbitron", FontFamily(Font(R.font.font_en_orbitron))),
        KeyFontOption("bungee", "Bungee", FontFamily(Font(R.font.font_en_bungee))),
        KeyFontOption("pressstart", "Press Start (Pixel)", FontFamily(Font(R.font.font_en_pressstart))),
        KeyFontOption("pacifico", "Pacifico", FontFamily(Font(R.font.font_en_pacifico))),
        KeyFontOption("lobster", "Lobster", FontFamily(Font(R.font.font_en_lobster))),
        KeyFontOption("indieflower", "Indie Flower", FontFamily(Font(R.font.font_en_indieflower))),
        KeyFontOption("specialelite", "Special Elite (Typewriter)", FontFamily(Font(R.font.font_en_specialelite)))
    )

    val banglaFonts: List<KeyFontOption> = listOf(
        KeyFontOption(DEFAULT_FONT, "Theme Default", null),
        KeyFontOption("sans", "System Bangla", FontFamily.SansSerif),
        KeyFontOption("hindsiliguri", "Hind Siliguri", FontFamily(Font(R.font.font_bn_hindsiliguri))),
        KeyFontOption("balooda", "Baloo Da 2", FontFamily(Font(R.font.font_bn_balooda))),
        KeyFontOption("tirobangla", "Tiro Bangla", FontFamily(Font(R.font.font_bn_tirobangla))),
        KeyFontOption("notoserif", "Noto Serif Bengali", FontFamily(Font(R.font.font_bn_notoserif))),
        KeyFontOption("galada", "Galada", FontFamily(Font(R.font.font_bn_galada))),
        KeyFontOption("atma", "Atma", FontFamily(Font(R.font.font_bn_atma))),
        KeyFontOption("mina", "Mina", FontFamily(Font(R.font.font_bn_mina)))
    )

    /**
     * Dot-matrix font in the style of Nothing phones (Doto, SIL OFL). Shipped as fixed (static)
     * font files for several weights, because loading the variable font with custom axis
     * settings silently fell back to the normal font on some phones.
     */
    private fun dotoFamily(rounded: Boolean): FontFamily = if (rounded) {
        FontFamily(
            Font(R.font.font_en_doto_round_300, FontWeight.W300),
            Font(R.font.font_en_doto_round_500, FontWeight.W500),
            Font(R.font.font_en_doto_round_700, FontWeight.W700),
            Font(R.font.font_en_doto_round_900, FontWeight.W900)
        )
    } else {
        FontFamily(
            Font(R.font.font_en_doto_square_500, FontWeight.W500),
            Font(R.font.font_en_doto_square_800, FontWeight.W800)
        )
    }

    /**
     * Font for a key label: the user's Bangla font for Bangla text, their English font for
     * everything else, or [themeFont] when they kept "Theme Default".
     */
    fun fontFor(text: String?, themeFont: FontFamily): FontFamily {
        val bangla = isBanglaText(text)
        val id = if (bangla) banglaFontId else englishFontId
        val list = if (bangla) banglaFonts else englishFonts
        return list.firstOrNull { it.id == id }?.family ?: themeFont
    }

    /** Weight for normal key labels. */
    val labelWeight: FontWeight get() = FontWeight(weight.coerceIn(100, 900))

    /** Slightly heavier weight, for keys that were already bolder than letters (e.g. ?123). */
    fun heavier(by: Int): FontWeight = FontWeight((weight + by).coerceIn(100, 900))

    fun nameFor(weight: Int): String = when (weight) {
        100 -> "Thin"
        200 -> "Extra Light"
        300 -> "Light"
        400 -> "Regular"
        500 -> "Medium"
        600 -> "Semi Bold"
        700 -> "Bold"
        800 -> "Extra Bold"
        else -> "Black"
    }
}
