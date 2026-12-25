package com.codepotro.borno.kiebord.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codepotro.borno.data.prefs.KiebordPreferences
import com.codepotro.borno.feature.ime.hardware.HardwareKeyboardDetector
import kotlin.math.roundToInt

@Composable
fun PreferencesScreen(
    preferences: KiebordPreferences,
    onUpdateVibrate: (Boolean) -> Unit,
    onUpdateVibrationType: (String) -> Unit = {},
    onUpdateVibrationStrength: (Int) -> Unit,
    onUpdateSound: (Boolean) -> Unit,
    onUpdateSoundVolume: (Int) -> Unit = {},
    onUpdateLongPressDelay: (Int) -> Unit,
    onUpdateLongPressPrimaryShortcuts: (Boolean) -> Unit = {},
    onUpdateLongPressPrimaryShortcutsSecondary: (Boolean) -> Unit = {},
    onUpdateShowNumberRow: (Boolean) -> Unit,
    onUpdateShowKeyPopups: (Boolean) -> Unit,
    onOpenChaosMode: () -> Unit = {},
    onUpdateKeyLabelWeight: (Int) -> Unit = {},
    onOpenKeyFonts: () -> Unit = {},
    onOpenEmojiStyle: () -> Unit = {},
    onUpdateSpaceBarBorder: (Boolean) -> Unit = {},
    onUpdateKeyLabelSize: (Int) -> Unit = {},
    onUpdateKeyHintSize: (Int) -> Unit = {},
    onUpdateShowSecondaryKeys: (Boolean) -> Unit = {},
    onUpdateShowGlobeKey: (Boolean) -> Unit = {},
    onUpdateShowEmojiKey: (Boolean) -> Unit = {},
    onUpdateCursorTrackpad: (Boolean) -> Unit = {},
    onUpdateOneHandedMode: (String) -> Unit,
    onUpdateLongPressDelete: (Boolean) -> Unit = {},
    onUpdateSelectiveDeleteMode: (String) -> Unit = {},
    onUpdateHardwareKeyboardEnabled: (Boolean) -> Unit = {},
    onUpdateHardwareShowToolbar: (Boolean) -> Unit = {},
    onUpdateHardwareShowOnScreenKeyboard: (Boolean) -> Unit = {},
    onUpdateHardwareLayoutSwitchShortcut: (String) -> Unit = {},
    onUpdateHardwareBanglaDigits: (Boolean) -> Unit = {},
    onUpdateHardwareEnglishCompose: (Boolean) -> Unit = {},
    onUpdateHardwareCandidateSelection: (Boolean) -> Unit = {},
    onUpdateHardwareDoubleSpacePeriod: (Boolean) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp)
    ) {
        SettingsCategoryHeader(title = "Haptic & Acoustic Feedback")

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsToggleItem(
                title = "Vibrate on Keypress",
                subtitle = "Subtle tactile feedback on key taps",
                checked = preferences.vibrateOnKeypress,
                position = GroupPosition.TOP,
                onCheckedChange = onUpdateVibrate
            )

            if (preferences.vibrateOnKeypress) {
                // Feedback Type Selector: Haptic vs Vibration
                val colors = LocalSettingsColors.current
                SettingsItemCard(position = GroupPosition.MIDDLE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isHaptic = preferences.vibrationType == KiebordPreferences.VIBRATION_TYPE_HAPTIC
                        val hapticBg = if (isHaptic) colors.accent.copy(alpha = 0.15f) else colors.inputBackground
                        val hapticBorder = if (isHaptic) colors.accent else colors.inputBorder
                        val hapticTint = if (isHaptic) colors.accent else colors.textSecondary
                        val hapticText = if (isHaptic) colors.accent else colors.textPrimary

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(hapticBg)
                                .border(1.dp, hapticBorder, RoundedCornerShape(10.dp))
                                .clickable { onUpdateVibrationType(KiebordPreferences.VIBRATION_TYPE_HAPTIC) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.TouchApp,
                                    contentDescription = null,
                                    tint = hapticTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Haptic",
                                    fontSize = 13.sp,
                                    fontWeight = if (isHaptic) FontWeight.Bold else FontWeight.Medium,
                                    color = hapticText
                                )
                            }
                        }

                        val isVibration = preferences.vibrationType == KiebordPreferences.VIBRATION_TYPE_VIBRATION
                        val vibrationBg = if (isVibration) colors.accent.copy(alpha = 0.15f) else colors.inputBackground
                        val vibrationBorder = if (isVibration) colors.accent else colors.inputBorder
                        val vibrationTint = if (isVibration) colors.accent else colors.textSecondary
                        val vibrationText = if (isVibration) colors.accent else colors.textPrimary

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(vibrationBg)
                                .border(1.dp, vibrationBorder, RoundedCornerShape(10.dp))
                                .clickable { onUpdateVibrationType(KiebordPreferences.VIBRATION_TYPE_VIBRATION) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Vibration,
                                    contentDescription = null,
                                    tint = vibrationTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Vibration",
                                    fontSize = 13.sp,
                                    fontWeight = if (isVibration) FontWeight.Bold else FontWeight.Medium,
                                    color = vibrationText
                                )
                            }
                        }
                    }
                }

                if (preferences.vibrationType == KiebordPreferences.VIBRATION_TYPE_VIBRATION) {
                    val strength = preferences.vibrationStrength
                    val strengthLabel = when {
                        strength <= 25 -> "Light ($strength%)"
                        strength <= 65 -> "Medium ($strength%)"
                        else -> "Strong ($strength%)"
                    }

                    SettingsSliderItem(
                        title = "Vibration Intensity",
                        subtitle = "Motor vibration pulse strength",
                        value = strength.toFloat(),
                        valueRange = 10f..100f,
                        steps = 8,
                        valueLabel = strengthLabel,
                        position = GroupPosition.MIDDLE,
                        onValueChange = { onUpdateVibrationStrength(it.toInt()) }
                    )
                }
            }

            SettingsToggleItem(
                title = "Sound on Keypress",
                subtitle = "Audible click feedback when typing (requires device sound on)",
                checked = preferences.soundOnKeypress,
                position = if (preferences.soundOnKeypress) GroupPosition.MIDDLE else GroupPosition.BOTTOM,
                onCheckedChange = onUpdateSound
            )

            AnimatedVisibility(
                visible = preferences.soundOnKeypress,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val volume = preferences.soundVolume
                val volumeLabel = "$volume%"

                SettingsSliderItem(
                    title = "Sound Volume",
                    subtitle = "Keypress click volume",
                    value = volume.toFloat(),
                    valueRange = 10f..100f,
                    steps = 8,
                    valueLabel = volumeLabel,
                    position = GroupPosition.BOTTOM,
                    onValueChange = { onUpdateSoundVolume(it.toInt()) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SettingsCategoryHeader(title = "Key Display & Popups")

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsToggleItem(
                title = "Dedicated Number Row",
                subtitle = "Display persistent 5th row of digits above letter keys",
                checked = preferences.showNumberRow,
                position = GroupPosition.TOP,
                onCheckedChange = onUpdateShowNumberRow
            )

            SettingsToggleItem(
                title = "Show Globe Key",
                subtitle = "Show language switch key beside Space bar",
                checked = preferences.showGlobeKey,
                position = GroupPosition.MIDDLE,
                onCheckedChange = onUpdateShowGlobeKey
            )

            AnimatedVisibility(
                visible = preferences.showGlobeKey,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                SettingsToggleItem(
                    title = "Replace with Emoji Key",
                    checked = preferences.showEmojiKey,
                    position = GroupPosition.MIDDLE,
                    onCheckedChange = onUpdateShowEmojiKey
                )
            }

            SettingsToggleItem(
                title = "Secondary Key Hints",
                subtitle = "Show secondary symbol hints on the corner of keycaps",
                checked = preferences.showSecondaryKeys,
                position = GroupPosition.MIDDLE,
                onCheckedChange = onUpdateShowSecondaryKeys
            )

            SettingsToggleItem(
                title = "Popup on Keypress",
                subtitle = "Show circular character preview popup when touching keys",
                checked = preferences.showKeyPopups,
                position = GroupPosition.MIDDLE,
                onCheckedChange = onUpdateShowKeyPopups
            )

            SettingsSliderItem(
                title = "Key Label Boldness",
                subtitle = "How thick the letters on the keys look",
                value = preferences.keyLabelWeight.toFloat(),
                valueRange = 100f..900f,
                steps = 7,
                valueLabel = com.codepotro.borno.feature.ime.ui.KeyLabelStyle.nameFor(preferences.keyLabelWeight),
                position = GroupPosition.MIDDLE,
                onValueChange = { onUpdateKeyLabelWeight(Math.round(it / 100f).coerceIn(1, 9) * 100) }
            )

            SettingsSliderItem(
                title = "Key Label Size",
                subtitle = "Size of the letters and numbers on the keys",
                value = preferences.keyLabelSize.toFloat(),
                valueRange = 60f..160f,
                steps = 19,
                valueLabel = "${preferences.keyLabelSize}%",
                position = GroupPosition.MIDDLE,
                onValueChange = { onUpdateKeyLabelSize(Math.round(it / 5f) * 5) }
            )

            SettingsSliderItem(
                title = "Hint Symbol Size",
                subtitle = "Size of the small symbols in key corners",
                value = preferences.keyHintSize.toFloat(),
                valueRange = 60f..160f,
                steps = 19,
                valueLabel = "${preferences.keyHintSize}%",
                position = GroupPosition.MIDDLE,
                onValueChange = { onUpdateKeyHintSize(Math.round(it / 5f) * 5) }
            )

            SettingsToggleItem(
                title = "Space Bar Border",
                subtitle = "Outline the English / বাংলা space bar, even when other keys have no border",
                checked = preferences.spaceBarBorder,
                position = GroupPosition.MIDDLE,
                onCheckedChange = onUpdateSpaceBarBorder
            )

            SettingsNavigationItem(
                title = "Emoji Style",
                subtitle = com.codepotro.borno.feature.ime.ui.emoji.EmojiFontManager.styleFor(preferences.emojiStyle).name,
                position = GroupPosition.MIDDLE,
                showChevron = true,
                onClick = onOpenEmojiStyle
            )

            SettingsNavigationItem(
                title = "Key Fonts",
                subtitle = "English: " + (com.codepotro.borno.feature.ime.ui.KeyLabelStyle.englishFonts.firstOrNull { it.id == preferences.keyFontEnglish }?.name ?: "Theme Default") +
                    " · Bangla: " + (com.codepotro.borno.feature.ime.ui.KeyLabelStyle.banglaFonts.firstOrNull { it.id == preferences.keyFontBangla }?.name ?: "Theme Default"),
                position = GroupPosition.MIDDLE,
                showChevron = true,
                onClick = onOpenKeyFonts
            )

            SettingsNavigationItem(
                title = "Chaos Mode",
                subtitle = if (preferences.chaosMode) "On · random colors & tilted keys" else "Off · random colors & tilted keys",
                position = GroupPosition.BOTTOM,
                showChevron = true,
                onClick = onOpenChaosMode
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        SettingsCategoryHeader(title = "Key Touch & Timing")

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            val delayMs = preferences.longPressDelayMs
            val delayLabel = "$delayMs ms"

            SettingsSliderItem(
                title = "Long-Press Delay",
                subtitle = "Hold duration required to trigger more-keys and symbols",
                value = delayMs.toFloat(),
                valueRange = 100f..600f,
                steps = 0,
                valueLabel = delayLabel,
                position = GroupPosition.TOP,
                onValueChange = {
                    val next = it.roundToInt().coerceIn(100, 600)
                    if (next != delayMs) {
                        onUpdateLongPressDelay(next)
                    }
                }
            )

            SettingsToggleItem(
                title = "Long-Press Primary Shortcuts",
                subtitle = "Show Select All, Cut, Copy, and Paste in key long-press menus",
                checked = preferences.longPressPrimaryShortcutsEnabled,
                position = if (preferences.longPressPrimaryShortcutsEnabled) GroupPosition.MIDDLE else GroupPosition.BOTTOM,
                onCheckedChange = onUpdateLongPressPrimaryShortcuts
            )

            AnimatedVisibility(
                visible = preferences.longPressPrimaryShortcutsEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                SettingsToggleItem(
                    title = "Make Shortcuts Secondary",
                    subtitle = "Slide to select Cut, Copy, Paste, and Select All instead of triggering by default",
                    checked = preferences.longPressPrimaryShortcutsSecondary,
                    position = GroupPosition.BOTTOM,
                    onCheckedChange = onUpdateLongPressPrimaryShortcutsSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SettingsCategoryHeader(title = "Physical / USB Keyboard")

        val context = LocalContext.current
        val connectedKeyboardName = remember(context) {
            HardwareKeyboardDetector.getConnectedKeyboardName(context)
        }
        val hwColors = LocalSettingsColors.current

        SettingsGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsItemCard(position = GroupPosition.TOP) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = null,
                        tint = if (connectedKeyboardName != null) hwColors.accent else hwColors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (connectedKeyboardName != null) "Keyboard Connected" else "No Physical Keyboard Detected",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = hwColors.textPrimary
                        )
                        Text(
                            text = connectedKeyboardName ?: "Connect a USB OTG or Bluetooth keyboard to type with active layouts",
                            fontSize = 12.sp,
                            color = hwColors.textSecondary
                        )
                    }
                }
            }

            SettingsToggleItem(
                title = "Enable Physical Keyboard Support",
                subtitle = "Route USB & Bluetooth keyboards through Phonetic, National, Unijoy, Probhat & m17n engines",
                checked = preferences.hardwareKeyboardEnabled,
                position = if (preferences.hardwareKeyboardEnabled) GroupPosition.MIDDLE else GroupPosition.BOTTOM,
                onCheckedChange = onUpdateHardwareKeyboardEnabled
            )

            AnimatedVisibility(
                visible = preferences.hardwareKeyboardEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    SettingsToggleItem(
                        title = "Show Compact Suggestion Bar",
                        subtitle = "Show active layout badge and live candidates when soft keyboard is hidden",
                        checked = preferences.hardwareShowToolbar,
                        position = GroupPosition.MIDDLE,
                        onCheckedChange = onUpdateHardwareShowToolbar
                    )

                    SettingsToggleItem(
                        title = "Show On-Screen Keyboard",
                        subtitle = "Keep full touch keyboard visible while a physical keyboard is connected",
                        checked = preferences.hardwareShowOnScreenKeyboard,
                        position = GroupPosition.MIDDLE,
                        onCheckedChange = onUpdateHardwareShowOnScreenKeyboard
                    )

                    SettingsItemCard(position = GroupPosition.MIDDLE) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Layout Switch Shortcut",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = hwColors.textPrimary
                            )
                            val shortcuts = listOf(
                                KiebordPreferences.HW_SHORTCUT_CTRL_SPACE to "Ctrl+Space",
                                KiebordPreferences.HW_SHORTCUT_SHIFT_SPACE to "Shift+Space",
                                KiebordPreferences.HW_SHORTCUT_ALT_SHIFT to "Alt+Shift",
                                KiebordPreferences.HW_SHORTCUT_META_SPACE to "Meta+Space"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                shortcuts.forEach { (id, label) ->
                                    val selected = preferences.hardwareLayoutSwitchShortcut == id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) hwColors.accent.copy(alpha = 0.16f) else hwColors.inputBackground)
                                            .border(1.dp, if (selected) hwColors.accent else hwColors.inputBorder, RoundedCornerShape(8.dp))
                                            .clickable { onUpdateHardwareLayoutSwitchShortcut(id) }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) hwColors.accent else hwColors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsToggleItem(
                        title = "Bangla Digits on Number Row",
                        subtitle = "Type ০–৯ on Bangla layouts (disable for English 0–9)",
                        checked = preferences.hardwareBanglaDigits,
                        position = GroupPosition.MIDDLE,
                        onCheckedChange = onUpdateHardwareBanglaDigits
                    )

                    SettingsToggleItem(
                        title = "English Suggestions & Shortcuts",
                        subtitle = "Compose English words for suggestions and personal dictionary shortcuts",
                        checked = preferences.hardwareEnglishCompose,
                        position = GroupPosition.MIDDLE,
                        onCheckedChange = onUpdateHardwareEnglishCompose
                    )

                    SettingsToggleItem(
                        title = "Keyboard Candidate Selection",
                        subtitle = "Use Tab / Arrows + Enter or Alt+1–9 to pick suggestions",
                        checked = preferences.hardwareCandidateSelection,
                        position = GroupPosition.MIDDLE,
                        onCheckedChange = onUpdateHardwareCandidateSelection
                    )

                    SettingsToggleItem(
                        title = "Double-Space Period",
                        subtitle = "Insert a period or dari on double-tap Space with physical keyboard",
                        checked = preferences.hardwareDoubleSpacePeriod,
                        position = GroupPosition.BOTTOM,
                        onCheckedChange = onUpdateHardwareDoubleSpacePeriod
                    )
                }
            }
        }
    }
}
