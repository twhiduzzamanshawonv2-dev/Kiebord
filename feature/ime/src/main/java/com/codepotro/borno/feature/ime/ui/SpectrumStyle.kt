package com.codepotro.borno.feature.ime.ui

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.codepotro.borno.common.model.KeyDef
import com.codepotro.borno.common.model.KeyType
import com.codepotro.borno.data.prefs.KiebordPreferences
import com.codepotro.borno.theme.ThemeRepository

/**
 * Colors for the built-in Orbit Spectrum theme: its own colors, any Chaos Mode color set,
 * a random mix, and colors picked for single keys.
 */
object SpectrumStyle {
    const val THEME_ID = ThemeRepository.ORBIT_SPECTRUM_ID
    const val PALETTE_ORIGINAL = "original"

    /** Stands in for the "theme color" slot some Chaos palettes have. */
    private val NEUTRAL_KEY = Color(0xFF41454E)

    val palettes: List<ChaosPalette> by lazy {
        val original = ChaosPalette(
            PALETTE_ORIGINAL, "Orbit Spectrum (original)",
            listOf(
                0xFFCE2810, 0xFFF2A93B, 0xFFADACB4, 0xFFE8457A, 0xFF4999FD,
                0xFF8B5CF6, 0xFF1FB5A8, 0xFF727679, 0xFF41454E
            ).map { Color(it) }
        )
        listOf(original) + ChaosMode.palettes
            .filter { it.id != KiebordPreferences.CHAOS_PALETTE_MONO }
            .map { p -> p.copy(colors = p.colors.map { if (it == Color.Unspecified) NEUTRAL_KEY else it }) }
    }

    fun paletteFor(id: String): ChaosPalette = palettes.firstOrNull { it.id == id } ?: palettes.first()

    /** A random color set other than [current]. */
    fun randomPaletteId(current: String): String {
        val choices = palettes.map { it.id }.filter { it != current }
        return choices.randomOrNull() ?: PALETTE_ORIGINAL
    }

    /** The id Orbit Spectrum uses for this key, or null if the theme doesn't color it. */
    fun keyId(key: KeyDef): String = when (key.type) {
        KeyType.CHARACTER -> key.label.lowercase()
        else -> key.type.name
    }

    /** Final color of every key (key id -> ARGB), or null for the theme's original look. */
    fun resolve(
        base: Map<String, Int>,
        paletteId: String,
        seed: Int,
        custom: Map<String, Int>
    ): Map<String, Int>? {
        if (base.isEmpty()) return null
        val untouched = paletteId == PALETTE_ORIGINAL && seed == 0
        if (untouched && custom.isEmpty()) return null

        val assigned: Map<String, Int> = if (untouched) {
            base
        } else {
            // Spread the set's colors evenly over the keys, then shuffle them with the seed so
            // every color is used about the same number of times.
            val colors = paletteFor(paletteId).colors.map { it.toArgb() }
            val keys = base.keys.toList()
            val pool = List(keys.size) { colors[it % colors.size] }
                .shuffled(kotlin.random.Random(seed * 31 + paletteId.hashCode()))
            keys.zip(pool).toMap()
        }
        val out = LinkedHashMap<String, Int>()
        for (key in base.keys) {
            out[key] = custom[key] ?: assigned[key] ?: base.getValue(key)
        }
        return out
    }

    /** Applies the user's Orbit Spectrum colors. Cheap to call often: it only works on changes. */
    fun sync(context: Context, prefs: KiebordPreferences): Boolean {
        val repo = ThemeRepository.getInstance(context)
        val colors = resolve(repo.spectrumBaseColors(), prefs.spectrumPalette, prefs.spectrumSeed, prefs.spectrumKeyColors)
        return repo.setSpectrumKeyColors(colors)
    }
}
