package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BorderAll
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AuraTypeSettings
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.AuraSwitchRow
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemePreference
import kotlin.math.roundToInt

private val CUSTOM_SWATCH_HEXES = listOf(
    0xFF7C3AEDL to "Violet",
    0xFF0EA5E9L to "Sky",
    0xFFD946EFL to "Fuchsia",
    0xFF14B8A6L to "Teal",
    0xFFF59E0BL to "Amber",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    settings: AuraTypeSettings,
    onThemeChange: (ThemePreference) -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    onCustomHexChange: (Long) -> Unit,
    onHeightChange: (Float) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onBordersChange: (Boolean) -> Unit,
    onNumberRowChange: (Boolean) -> Unit,
    onEmojiShortcutChange: (Boolean) -> Unit,
    onKeySoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.customize_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.customize_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Live Keyboard Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuraSectionHeader(title = stringResource(R.string.customize_preview_label))
                    MiniKeyboardPreview(settings = settings)
                }
            }

            // Appearance Card
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.customize_appearance),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.customize_theme_mode),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_mode_selector"),
                    ) {
                        val modes = ThemePreference.entries
                        modes.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = settings.themePreference == mode,
                                onClick = { onThemeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                modifier = Modifier.testTag("theme_${mode.key}"),
                            ) {
                                Text(mode.displayName, maxLines = 1)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = stringResource(R.string.customize_accent_color),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AccentPreset.entries.filter { it != AccentPreset.CUSTOM }.forEach { preset ->
                            val selected = settings.accentPreset == preset
                            AccentSwatch(
                                color = preset.lightPrimary,
                                label = preset.displayName,
                                selected = selected,
                                tag = "accent_${preset.key}",
                                onClick = { onAccentChange(preset) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Custom Accent Swatches",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CUSTOM_SWATCH_HEXES.forEach { (hex, name) ->
                            val selected = settings.accentPreset == AccentPreset.CUSTOM &&
                                settings.customAccentHex == hex
                            FilterChip(
                                selected = selected,
                                onClick = { onCustomHexChange(hex) },
                                label = { Text(name) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex or 0xFF000000L))
                                    )
                                },
                                modifier = Modifier.testTag("custom_accent_${name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Layout & Typing Card
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.customize_layout),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Height Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Height,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.customize_height),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Text(
                            text = "${(settings.keyboardHeightScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = settings.keyboardHeightScale,
                        onValueChange = onHeightChange,
                        valueRange = 0.85f..1.25f,
                        steps = 7,
                        modifier = Modifier.testTag("keyboard_height_slider"),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Font Size Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatSize,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.customize_font_size),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Text(
                            text = "${settings.keyFontSizeSp.roundToInt()} sp",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = settings.keyFontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 15f..23f,
                        steps = 7,
                        modifier = Modifier.testTag("keyboard_font_size_slider"),
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    AuraSwitchRow(
                        title = stringResource(R.string.customize_key_borders),
                        subtitle = stringResource(R.string.customize_key_borders_desc),
                        checked = settings.keyBordersEnabled,
                        icon = Icons.Rounded.BorderAll,
                        testTag = "toggle_key_borders",
                        onCheckedChange = onBordersChange,
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    AuraSwitchRow(
                        title = stringResource(R.string.customize_number_row),
                        subtitle = stringResource(R.string.customize_number_row_desc),
                        checked = settings.numberRowEnabled,
                        icon = Icons.Rounded.Numbers,
                        testTag = "toggle_number_row",
                        onCheckedChange = onNumberRowChange,
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    AuraSwitchRow(
                        title = stringResource(R.string.customize_emoji_shortcut),
                        subtitle = stringResource(R.string.customize_emoji_shortcut_desc),
                        checked = settings.emojiShortcutEnabled,
                        icon = Icons.Rounded.Mood,
                        testTag = "toggle_emoji_shortcut",
                        onCheckedChange = onEmojiShortcutChange,
                    )
                }
            }

            // Feedback Card
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.customize_feedback),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AuraSwitchRow(
                        title = stringResource(R.string.customize_key_sound),
                        subtitle = stringResource(R.string.customize_key_sound_desc),
                        checked = settings.keySoundEnabled,
                        icon = Icons.Rounded.VolumeUp,
                        testTag = "toggle_key_sound",
                        onCheckedChange = onKeySoundChange,
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    AuraSwitchRow(
                        title = stringResource(R.string.customize_vibration),
                        subtitle = stringResource(R.string.customize_vibration_desc),
                        checked = settings.hapticFeedbackEnabled,
                        icon = Icons.Rounded.Vibration,
                        testTag = "toggle_haptic_feedback",
                        onCheckedChange = onVibrationChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccentSwatch(
    color: Color,
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .semantics { contentDescription = "$label accent color" }
            .testTag(tag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (selected) {
                        Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f), CircleShape)
                    } else {
                        Modifier
                    }
                ),
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun MiniKeyboardPreview(settings: AuraTypeSettings) {
    val keyHeight = (30f * settings.keyboardHeightScale).dp
    val previewTextSp = (settings.keyFontSizeSp * 0.70f).sp

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Toolbar preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "AI Fix",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                listOf("Rewrite", "Tone").forEach { chip ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (settings.numberRowEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEach { d ->
                        PreviewKey(
                            label = d,
                            height = (keyHeight.value * 0.78f).dp,
                            fontSizeSp = (settings.keyFontSizeSp * 0.60f),
                            showBorder = settings.keyBordersEnabled,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { k ->
                    PreviewKey(
                        label = k,
                        height = keyHeight,
                        fontSizeSp = previewTextSp.value,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { k ->
                    PreviewKey(
                        label = k,
                        height = keyHeight,
                        fontSizeSp = previewTextSp.value,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreviewKey(
                    label = "?123",
                    height = keyHeight,
                    fontSizeSp = 10f,
                    showBorder = settings.keyBordersEnabled,
                    isSecondary = true,
                    modifier = Modifier.weight(1.3f),
                )
                if (settings.emojiShortcutEnabled) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = if (settings.keyBordersEnabled) {
                            BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .weight(0.9f)
                            .height(keyHeight),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Mood,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
                PreviewKey(
                    label = "AuraType",
                    height = keyHeight,
                    fontSizeSp = 10f,
                    showBorder = settings.keyBordersEnabled,
                    modifier = Modifier.weight(if (settings.emojiShortcutEnabled) 3.8f else 4.7f),
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = if (settings.keyBordersEnabled) {
                        BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    } else {
                        null
                    },
                    modifier = Modifier
                        .weight(1.1f)
                        .height(keyHeight),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(keyHeight),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewKey(
    label: String,
    height: androidx.compose.ui.unit.Dp,
    fontSizeSp: Float,
    showBorder: Boolean,
    modifier: Modifier = Modifier,
    isSecondary: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSecondary) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = if (showBorder) BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = modifier.height(height),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
