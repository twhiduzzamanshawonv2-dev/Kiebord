package com.codepotro.borno.kiebord.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.codepotro.borno.common.model.KeyboardLayoutDef
import com.codepotro.borno.common.model.ShiftState
import com.codepotro.borno.data.layout.PredefinedLayouts
import com.codepotro.borno.data.prefs.KiebordPreferences
import com.codepotro.borno.feature.ime.ui.ChaosMode
import com.codepotro.borno.feature.ime.ui.KeyboardRootView
import com.codepotro.borno.feature.ime.ui.ScaledKeyboardPreview
import com.codepotro.borno.theme.KiebordTheme
import com.codepotro.borno.theme.ThemeRepository

/** Keyboard preview that shows the current Chaos Mode look. */
@Composable
internal fun ChaosKeyboardPreview(
    preferences: KiebordPreferences,
    layout: KeyboardLayoutDef = PredefinedLayouts.EnglishQwerty,
    interactive: Boolean = false,
    onKeyTap: (KeyDef) -> Unit = {}
) {
    val colors = LocalSettingsColors.current
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val scheme = remember(preferences.theme, preferences.chaosMode, preferences.chaosBackground, isDark) {
        ChaosMode.applyBackground(
            ThemeRepository.getInstance(context).getColorScheme(preferences.theme, context, isDark = isDark),
            preferences
        )
    }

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
                    layout = layout,
                    shiftState = ShiftState.UNSHIFTED,
                    onKeyTap = onKeyTap,
                    onKeyLongPress = {},
                    showKeyBorders = preferences.showKeyBorders,
                    showKeyShadows = preferences.showKeyShadows,
                    defaultShowNumberRow = preferences.showNumberRow,
                    showGlobeKey = preferences.showGlobeKey,
                    showEmojiKey = preferences.showEmojiKey,
                    defaultShowSecondaryKeys = preferences.showSecondaryKeys,
                    defaultShowKeyPopups = false,
                    enablePopupHeadroom = false,
                    heightScalePortrait = 1f,
                    applySystemInsets = false,
                    isInteractive = interactive,
                    navBarBottomInset = 0.dp
                )
            }
        }
    }
}

@Composable
fun ChaosModeScreen(
    preferences: KiebordPreferences,
    onUpdateEnabled: (Boolean) -> Unit,
    onUpdateMaxRotation: (Int) -> Unit,
    onUpdatePalette: (String) -> Unit,
    onUpdateBackground: (String) -> Unit,
    onShuffle: () -> Unit,
    onOpenKeyColors: () -> Unit,
    onUpdateRotationStyle: (String) -> Unit = {},
    onUpdateKeyBorder: (String) -> Unit = {},
    onUpdateContrast: (Int) -> Unit = {},
    onUpdateVibrance: (Int) -> Unit = {},
    onUpdateIncludeSpace: (Boolean) -> Unit = {},
    onUpdateIncludeHints: (Boolean) -> Unit = {},
    onUpdateRotateBottomRow: (Boolean) -> Unit = {},
    onUpdateSpaceBorder: (Boolean) -> Unit = {},
    onResetLook: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ChaosKeyboardPreview(preferences = preferences)
        Spacer(modifier = Modifier.height(8.dp))

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsToggleItem(
                title = "Chaos Mode",
                subtitle = "Give every key label a random color and a random tilt",
                checked = preferences.chaosMode,
                position = GroupPosition.ALONE,
                onCheckedChange = onUpdateEnabled
            )
        }

        if (preferences.chaosMode) {
            Spacer(modifier = Modifier.height(8.dp))
            SettingsCategoryHeader(title = "Rotation")

            SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsSliderItem(
                    title = "Maximum Rotation",
                    subtitle = "Keys turn up to this many degrees either way (0° = straight, 360° = any direction)",
                    value = preferences.chaosMaxRotation.toFloat(),
                    valueRange = 0f..360f,
                    steps = 71,
                    valueLabel = "${preferences.chaosMaxRotation}°",
                    position = GroupPosition.TOP,
                    onValueChange = { onUpdateMaxRotation(Math.round(it / 5f) * 5) }
                )
                SettingsRadioOption(
                    title = "Every Key Different",
                    subtitle = "No two keys share the same angle",
                    selected = preferences.chaosRotationStyle != KiebordPreferences.CHAOS_ROTATION_RANDOM,
                    position = GroupPosition.MIDDLE,
                    onSelect = { onUpdateRotationStyle(KiebordPreferences.CHAOS_ROTATION_UNIQUE) }
                )
                SettingsRadioOption(
                    title = "Fully Random",
                    subtitle = "Each key picks its own angle; some may look alike",
                    selected = preferences.chaosRotationStyle == KiebordPreferences.CHAOS_ROTATION_RANDOM,
                    position = GroupPosition.MIDDLE,
                    onSelect = { onUpdateRotationStyle(KiebordPreferences.CHAOS_ROTATION_RANDOM) }
                )
                SettingsToggleItem(
                    title = "Rotate Bottom Row",
                    subtitle = if (preferences.chaosRotateBottomRow) "?123, comma, space, period and enter rotate too"
                    else "?123, comma, space, period and enter stay straight",
                    checked = preferences.chaosRotateBottomRow,
                    position = GroupPosition.MIDDLE,
                    onCheckedChange = onUpdateRotateBottomRow
                )
                SettingsNavigationItem(
                    title = "Shuffle",
                    subtitle = "Pick a new random mix of colors and angles",
                    position = GroupPosition.BOTTOM,
                    onClick = onShuffle
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingsCategoryHeader(title = "Colors")

            SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsSliderItem(
                    title = "Vibrance",
                    subtitle = "Lower = softer colors, higher = brighter, punchier colors",
                    value = preferences.chaosVibrance.toFloat(),
                    valueRange = 0f..100f,
                    steps = 19,
                    valueLabel = "${preferences.chaosVibrance}%",
                    position = GroupPosition.TOP,
                    onValueChange = { onUpdateVibrance(Math.round(it / 5f) * 5) }
                )
                SettingsSliderItem(
                    title = "Contrast",
                    subtitle = "How strongly colors are pushed away from the background so they stay readable",
                    value = preferences.chaosContrast.toFloat(),
                    valueRange = 0f..100f,
                    steps = 19,
                    valueLabel = if (preferences.chaosContrast == 0) "Off" else "${preferences.chaosContrast}%",
                    position = GroupPosition.BOTTOM,
                    onValueChange = { onUpdateContrast(Math.round(it / 5f) * 5) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingsCategoryHeader(title = "Color Set")

            SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                val palettes = ChaosMode.palettes
                palettes.forEachIndexed { index, palette ->
                    val position = when (index) {
                        0 -> GroupPosition.TOP
                        palettes.lastIndex -> GroupPosition.BOTTOM
                        else -> GroupPosition.MIDDLE
                    }
                    ChaosPaletteOption(
                        name = palette.name,
                        swatches = palette.colors,
                        selected = preferences.chaosPalette == palette.id,
                        position = position,
                        onSelect = { onUpdatePalette(palette.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingsCategoryHeader(title = "Background")

            SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsRadioOption(
                    title = "Current Theme",
                    subtitle = "Keep your selected keyboard theme",
                    selected = preferences.chaosBackground == KiebordPreferences.CHAOS_BG_THEME,
                    position = GroupPosition.TOP,
                    onSelect = { onUpdateBackground(KiebordPreferences.CHAOS_BG_THEME) }
                )
                SettingsRadioOption(
                    title = "White",
                    subtitle = "Plain white keyboard",
                    selected = preferences.chaosBackground == KiebordPreferences.CHAOS_BG_WHITE,
                    position = GroupPosition.MIDDLE,
                    onSelect = { onUpdateBackground(KiebordPreferences.CHAOS_BG_WHITE) }
                )
                SettingsRadioOption(
                    title = "AMOLED Black",
                    subtitle = "Pure black keyboard, saves battery on OLED screens",
                    selected = preferences.chaosBackground == KiebordPreferences.CHAOS_BG_AMOLED,
                    position = GroupPosition.BOTTOM,
                    onSelect = { onUpdateBackground(KiebordPreferences.CHAOS_BG_AMOLED) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingsCategoryHeader(title = "Key Borders")

            SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsRadioOption(
                    title = "None",
                    subtitle = "Floating letters, no key outlines",
                    selected = preferences.chaosKeyBorder == KiebordPreferences.CHAOS_BORDER_NONE,
                    position = GroupPosition.TOP,
                    onSelect = { onUpdateKeyBorder(KiebordPreferences.CHAOS_BORDER_NONE) }
                )
                SettingsRadioOption(
                    title = "Outline",
                    subtitle = "Thin neutral outline around every key",
                    selected = preferences.chaosKeyBorder == KiebordPreferences.CHAOS_BORDER_OUTLINE,
                    position = GroupPosition.MIDDLE,
                    onSelect = { onUpdateKeyBorder(KiebordPreferences.CHAOS_BORDER_OUTLINE) }
                )
                SettingsRadioOption(
                    title = "Colored Outline",
                    subtitle = "Each key's outline matches its letter color",
                    selected = preferences.chaosKeyBorder == KiebordPreferences.CHAOS_BORDER_COLORED,
                    position = GroupPosition.MIDDLE,
                    onSelect = { onUpdateKeyBorder(KiebordPreferences.CHAOS_BORDER_COLORED) }
                )
                SettingsRadioOption(
                    title = "Boxes",
                    subtitle = "Soft filled key tiles with an outline",
                    selected = preferences.chaosKeyBorder == KiebordPreferences.CHAOS_BORDER_BOXES,
                    position = GroupPosition.MIDDLE,
                    onSelect = { onUpdateKeyBorder(KiebordPreferences.CHAOS_BORDER_BOXES) }
                )
                SettingsToggleItem(
                    title = "Space Bar Border",
                    subtitle = "Outline the English / বাংলা space bar, even if other keys have no border. Same switch as in Preferences",
                    checked = preferences.spaceBarBorder,
                    position = GroupPosition.BOTTOM,
                    onCheckedChange = onUpdateSpaceBorder
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingsCategoryHeader(title = "More")

            SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                val count = preferences.chaosKeyColors.size
                SettingsNavigationItem(
                    title = "Customize Key Colors",
                    subtitle = if (count == 0) "Tap any key to give it your own color"
                    else "$count key${if (count == 1) "" else "s"} with a custom color",
                    position = GroupPosition.TOP,
                    showChevron = true,
                    onClick = onOpenKeyColors
                )
                SettingsToggleItem(
                    title = "Include Space Bar",
                    subtitle = "Color and rotate the space bar label too",
                    checked = preferences.chaosIncludeSpace,
                    position = GroupPosition.MIDDLE,
                    onCheckedChange = onUpdateIncludeSpace
                )
                SettingsToggleItem(
                    title = "Include Hint Symbols",
                    subtitle = "Color and rotate the small symbols in key corners",
                    checked = preferences.chaosIncludeHints,
                    position = GroupPosition.MIDDLE,
                    onCheckedChange = onUpdateIncludeHints
                )
                SettingsNavigationItem(
                    title = "Reset Chaos Look",
                    subtitle = "Put rotation, colors, borders and key colors back to default",
                    position = GroupPosition.BOTTOM,
                    onClick = onResetLook
                )
            }
        }
    }
}

@Composable
private fun ChaosPaletteOption(
    name: String,
    swatches: List<Color>,
    selected: Boolean,
    position: GroupPosition,
    onSelect: () -> Unit
) {
    val colors = LocalSettingsColors.current
    val shape = remember(position) { getGroupItemShape(position) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.cardBackground)
            .clickable(onClick = onSelect)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                swatches.forEach { c ->
                    val shown = if (c == Color.Unspecified) colors.textPrimary else c
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(shown)
                            .border(1.dp, colors.cardBorder, CircleShape)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) colors.accent else colors.textSecondary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(colors.accent))
            }
        }
    }
}

private data class ChaosLayoutChoice(val name: String, val layout: KeyboardLayoutDef)

@Composable
fun ChaosKeyColorsScreen(
    preferences: KiebordPreferences,
    onSetKeyColor: (String, Int?) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit = {}
) {
    val colors = LocalSettingsColors.current
    val scrollState = rememberScrollState()
    val layouts = remember {
        listOf(
            ChaosLayoutChoice("English", PredefinedLayouts.EnglishQwerty),
            ChaosLayoutChoice("Borno", PredefinedLayouts.BengaliBorno),
            ChaosLayoutChoice("National", PredefinedLayouts.BengaliNational),
            ChaosLayoutChoice("Avro", PredefinedLayouts.BengaliAvro),
            ChaosLayoutChoice("Probhat", PredefinedLayouts.BengaliProbhat),
            ChaosLayoutChoice("Symbols", PredefinedLayouts.Symbols)
        )
    }
    var layoutIndex by remember { mutableStateOf(0) }
    var editingKey by remember { mutableStateOf<KeyDef?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Tap a key to choose its color. Keys you don't change stay random.",
            fontSize = 13.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            layouts.forEachIndexed { index, choice ->
                val selected = index == layoutIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.accent else colors.cardBackground)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                        .clickable { layoutIndex = index }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = choice.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) (if (colors.isDark) Color(0xFF0F141C) else Color.White) else colors.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        ChaosKeyboardPreview(
            preferences = preferences,
            layout = layouts[layoutIndex].layout,
            interactive = true,
            onKeyTap = { key -> if (ChaosMode.appliesTo(key)) editingKey = key }
        )
        Spacer(modifier = Modifier.height(12.dp))

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsNavigationItem(
                title = "Reset All Key Colors",
                subtitle = "Make every key random again",
                position = GroupPosition.ALONE,
                onClick = onClearAll
            )
        }
    }

    editingKey?.let { key ->
        val id = ChaosMode.keyId(key)
        ChaosColorPickerDialog(
            keyLabel = key.label.ifBlank { key.type.name.lowercase().replaceFirstChar { it.uppercase() } },
            current = preferences.chaosKeyColors[id]?.let { Color(it) },
            onPick = { color ->
                onSetKeyColor(id, color?.toArgb())
                editingKey = null
            },
            onDismiss = { editingKey = null }
        )
    }
}

@Composable
private fun ChaosColorPickerDialog(
    keyLabel: String,
    current: Color?,
    onPick: (Color?) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSettingsColors.current
    var hex by remember {
        mutableStateOf(current?.let { String.format("%06X", it.toArgb() and 0xFFFFFF) } ?: "")
    }
    val parsedHex = remember(hex) {
        val clean = hex.trim().removePrefix("#")
        if (clean.length == 6) clean.toLongOrNull(16)?.let { Color((0xFF000000 or it).toInt()) } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Color for \"$keyLabel\"") },
        text = {
            Column {
                ChaosMode.pickerColors.chunked(6).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEach { c ->
                            val isCurrent = current != null && current.toArgb() == c.toArgb()
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        if (isCurrent) 3.dp else 1.dp,
                                        if (isCurrent) colors.accent else colors.cardBorder,
                                        CircleShape
                                    )
                                    .clickable { onPick(c) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = hex,
                        onValueChange = { hex = it.take(7) },
                        label = { Text("Hex color, e.g. FF8800") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(parsedHex ?: Color.Transparent)
                            .border(1.dp, colors.cardBorder, CircleShape)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = parsedHex != null, onClick = { onPick(parsedHex) }) {
                Text("Use Hex")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onPick(null) }) { Text("Random") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun KeyFontsScreen(
    preferences: KiebordPreferences,
    onUpdateEnglishFont: (String) -> Unit,
    onUpdateBanglaFont: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var previewBangla by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ChaosKeyboardPreview(
            preferences = preferences,
            layout = if (previewBangla) PredefinedLayouts.BengaliBorno else PredefinedLayouts.EnglishQwerty
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FontPreviewChip("English preview", selected = !previewBangla) { previewBangla = false }
            FontPreviewChip("বাংলা preview", selected = previewBangla) { previewBangla = true }
        }

        SettingsCategoryHeader(title = "English Keys")
        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            val fonts = com.codepotro.borno.feature.ime.ui.KeyLabelStyle.englishFonts
            fonts.forEachIndexed { index, font ->
                KeyFontOptionRow(
                    name = font.name,
                    sample = "Aa Bb Qq 123",
                    family = font.family,
                    selected = preferences.keyFontEnglish == font.id,
                    position = groupPositionFor(index, fonts.lastIndex),
                    onSelect = {
                        previewBangla = false
                        onUpdateEnglishFont(font.id)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SettingsCategoryHeader(title = "Bangla Keys")
        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            val fonts = com.codepotro.borno.feature.ime.ui.KeyLabelStyle.banglaFonts
            fonts.forEachIndexed { index, font ->
                KeyFontOptionRow(
                    name = font.name,
                    sample = "অ আ ক খ ৎ ১২৩",
                    family = font.family,
                    selected = preferences.keyFontBangla == font.id,
                    position = groupPositionFor(index, fonts.lastIndex),
                    onSelect = {
                        previewBangla = true
                        onUpdateBanglaFont(font.id)
                    }
                )
            }
        }
    }
}

private fun groupPositionFor(index: Int, lastIndex: Int): GroupPosition = when {
    lastIndex == 0 -> GroupPosition.ALONE
    index == 0 -> GroupPosition.TOP
    index == lastIndex -> GroupPosition.BOTTOM
    else -> GroupPosition.MIDDLE
}

@Composable
private fun FontPreviewChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalSettingsColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.accent else colors.cardBackground)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) (if (colors.isDark) Color(0xFF0F141C) else Color.White) else colors.textPrimary
        )
    }
}

@Composable
private fun KeyFontOptionRow(
    name: String,
    sample: String,
    family: androidx.compose.ui.text.font.FontFamily?,
    selected: Boolean,
    position: GroupPosition,
    onSelect: () -> Unit
) {
    val colors = LocalSettingsColors.current
    val shape = remember(position) { getGroupItemShape(position) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.cardBackground)
            .clickable(onClick = onSelect)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sample,
                fontSize = 20.sp,
                fontFamily = family,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) colors.accent else colors.textSecondary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(colors.accent))
            }
        }
    }
}

@Composable
fun EmojiStyleScreen(
    preferences: KiebordPreferences,
    onUpdateEmojiStyle: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    val colors = LocalSettingsColors.current
    val styles = com.codepotro.borno.feature.ime.ui.emoji.EmojiFontManager.styles
    val previews = mapOf(
        "noto3d" to com.codepotro.borno.kiebord.R.drawable.emoji_style_preview_noto3d,
        "noto" to com.codepotro.borno.kiebord.R.drawable.emoji_style_preview_noto,
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Changes how emoji look inside the keyboard: the emoji panel, emoji search and suggestions. " +
                "Apps you send emoji to still show them in their own style.",
            fontSize = 13.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            styles.forEachIndexed { index, style ->
                val shape = remember(index) { getGroupItemShape(groupPositionFor(index, styles.lastIndex)) }
                val selected = (preferences.emojiStyle.ifBlank { "system" }) == style.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colors.cardBackground)
                        .clickable { onUpdateEmojiStyle(style.id) }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = style.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        val preview = previews[style.id]
                        if (preview != null) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(preview),
                                contentDescription = "${style.name} emoji preview",
                                modifier = Modifier.height(28.dp)
                            )
                        } else {
                            Text(text = "😀😂🥹😍👍❤️🔥🎉", fontSize = 21.sp, maxLines = 1)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = style.credit, fontSize = 11.sp, color = colors.textSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(2.dp, if (selected) colors.accent else colors.textSecondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(colors.accent))
                        }
                    }
                }
            }
        }
        Text(
            text = "A new choice applies the next time you open the emoji panel.",
            fontSize = 12.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )
    }
}
