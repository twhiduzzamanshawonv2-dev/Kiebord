package com.codepotro.borno.kiebord.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codepotro.borno.common.model.KeyDef
import com.codepotro.borno.common.model.ShiftState
import com.codepotro.borno.data.layout.PredefinedLayouts
import com.codepotro.borno.data.prefs.KiebordPreferences
import com.codepotro.borno.feature.ime.ui.KeyboardRootView
import com.codepotro.borno.feature.ime.ui.ScaledKeyboardPreview
import com.codepotro.borno.feature.ime.ui.SpectrumStyle
import com.codepotro.borno.theme.KiebordTheme
import com.codepotro.borno.theme.ThemeRepository

/** Edit the key colors of the built-in Orbit Spectrum theme. */
@Composable
fun SpectrumColorsScreen(
    preferences: KiebordPreferences,
    onUseTheme: () -> Unit,
    onUpdatePalette: (String) -> Unit,
    onRandom: (String) -> Unit,
    onShuffle: () -> Unit,
    onSetKeyColor: (String, Int?) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit = {}
) {
    val colors = LocalSettingsColors.current
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val scrollState = rememberScrollState()
    var editingKey by remember { mutableStateOf<KeyDef?>(null) }

    val repo = remember(context) { ThemeRepository.getInstance(context) }
    val baseColors = remember(repo) { repo.spectrumBaseColors() }
    val scheme = remember(
        isDark, preferences.spectrumPalette, preferences.spectrumSeed, preferences.spectrumKeyColors
    ) {
        SpectrumStyle.sync(context, preferences)
        repo.getColorScheme(SpectrumStyle.THEME_ID, context, isDark = isDark)
    }
    val resolved = remember(preferences.spectrumPalette, preferences.spectrumSeed, preferences.spectrumKeyColors, baseColors) {
        SpectrumStyle.resolve(baseColors, preferences.spectrumPalette, preferences.spectrumSeed, preferences.spectrumKeyColors)
            ?: baseColors
    }
    val isActive = preferences.theme == SpectrumStyle.THEME_ID

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        KiebordTheme(colorScheme = scheme) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                    .background(scheme.containerBackground)
            ) {
                ScaledKeyboardPreview(modifier = Modifier.fillMaxWidth()) {
                    KeyboardRootView(
                        layout = PredefinedLayouts.EnglishQwerty,
                        shiftState = ShiftState.UNSHIFTED,
                        onKeyTap = { key ->
                            if (SpectrumStyle.keyId(key) in baseColors) editingKey = key
                        },
                        onKeyLongPress = {},
                        showKeyBorders = preferences.showKeyBorders,
                        showKeyShadows = preferences.showKeyShadows,
                        defaultShowNumberRow = true,
                        showGlobeKey = preferences.showGlobeKey,
                        showEmojiKey = preferences.showEmojiKey,
                        defaultShowSecondaryKeys = preferences.showSecondaryKeys,
                        defaultShowKeyPopups = false,
                        enablePopupHeadroom = false,
                        heightScalePortrait = 1f,
                        applySystemInsets = false,
                        isInteractive = true,
                        navBarBottomInset = 0.dp
                    )
                }
            }
        }

        Text(
            text = "Tap a key to pick its color.",
            fontSize = 13.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SpectrumActionButton(
                text = "Random",
                filled = true,
                modifier = Modifier.weight(1f),
                onClick = { onRandom(SpectrumStyle.randomPaletteId(preferences.spectrumPalette)) }
            )
            SpectrumActionButton(
                text = "Shuffle",
                filled = false,
                modifier = Modifier.weight(1f),
                onClick = onShuffle
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (!isActive) {
                SettingsNavigationItem(
                    title = "Use Orbit Spectrum",
                    subtitle = "Switch your keyboard to this theme",
                    position = GroupPosition.TOP,
                    onClick = onUseTheme
                )
            }
            SettingsNavigationItem(
                title = "Reset to Original",
                subtitle = if (preferences.spectrumKeyColors.isEmpty()) "Back to Orbit Spectrum's own colors"
                else "Back to Orbit Spectrum's own colors (clears ${preferences.spectrumKeyColors.size} picked keys)",
                position = if (isActive) GroupPosition.ALONE else GroupPosition.BOTTOM,
                onClick = onReset
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        SettingsCategoryHeader(title = "Color Sets")

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            val palettes = SpectrumStyle.palettes
            palettes.forEachIndexed { index, palette ->
                ChaosPaletteOption(
                    name = palette.name,
                    swatches = palette.colors,
                    selected = preferences.spectrumPalette == palette.id,
                    position = spectrumGroupPosition(index, palettes.lastIndex),
                    onSelect = { onUpdatePalette(palette.id) }
                )
            }
        }
    }

    editingKey?.let { key ->
        val id = SpectrumStyle.keyId(key)
        ChaosColorPickerDialog(
            keyLabel = key.label.ifBlank { key.type.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() } },
            current = (preferences.spectrumKeyColors[id] ?: resolved[id])?.let { Color(it) },
            onPick = { color ->
                onSetKeyColor(id, color?.toArgb())
                editingKey = null
            },
            onDismiss = { editingKey = null },
            clearLabel = "Default"
        )
    }
}

@Composable
private fun SpectrumActionButton(
    text: String,
    filled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalSettingsColors.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(if (filled) colors.accent else colors.cardBackground)
            .border(1.dp, if (filled) colors.accent else colors.cardBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (filled) (if (colors.isDark) Color(0xFF0F141C) else Color.White) else colors.textPrimary
        )
    }
}

private fun spectrumGroupPosition(index: Int, lastIndex: Int): GroupPosition = when {
    lastIndex == 0 -> GroupPosition.ALONE
    index == 0 -> GroupPosition.TOP
    index == lastIndex -> GroupPosition.BOTTOM
    else -> GroupPosition.MIDDLE
}
