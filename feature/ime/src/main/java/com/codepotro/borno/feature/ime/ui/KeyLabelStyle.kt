package com.codepotro.borno.feature.ime.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight

/**
 * User-chosen boldness of key labels. Set from preferences by the IME service and the
 * settings app. 500 (Medium) is Kiebord's original look.
 */
object KeyLabelStyle {
    var weight by mutableIntStateOf(500)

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
