package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.KeyboardActivationStatus
import com.example.data.KeyboardStatusChecker
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraIconBadge
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.AuraStatusPill
import com.example.ui.components.AuraTypeLogoMark
import com.example.ui.theme.LocalAuraStatusColors

private data class AiShortcutItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tag: String,
)

@Composable
fun HomeScreen(
    keyboardStatus: KeyboardActivationStatus,
    onRefreshStatus: () -> Unit,
    onNavigateSetup: () -> Unit,
    onNavigateCustomize: () -> Unit,
    onNavigateAiSettings: () -> Unit,
    onNavigatePrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val statusColors = LocalAuraStatusColors.current

    val shortcuts = listOf(
        AiShortcutItem("Grammar Fix", "Spelling & punctuation", Icons.Rounded.Spellcheck, "shortcut_grammar"),
        AiShortcutItem("AI Rewrite", "Natural phrasing", Icons.Rounded.EditNote, "shortcut_rewrite"),
        AiShortcutItem("Tone Changer", "5 writing styles", Icons.Rounded.Tune, "shortcut_tone"),
        AiShortcutItem("Hinglish → EN", "Instant English", Icons.Rounded.Translate, "shortcut_hinglish"),
        AiShortcutItem("Professional", "Work-ready polish", Icons.Rounded.WorkOutline, "shortcut_professional"),
        AiShortcutItem("Vocab Booster", "Stronger expressions", Icons.AutoMirrored.Rounded.MenuBook, "shortcut_vocab"),
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Brand Top Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AuraTypeLogoMark(size = 40.dp)
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onNavigateCustomize,
                        modifier = Modifier.testTag("home_style_icon_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = stringResource(R.string.customize_title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Hero Atmospheric Banner Card
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_auratype_hero_1798315374420)
                } else {
                    null
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1B1133)),
                ) {
                    AsyncImage(
                        model = R.drawable.img_auratype_hero_1798315374420,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xEE180D2E),
                                        Color(0xAA2E1065),
                                        Color(0x441B1133),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFDDD6FE),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(R.string.home_welcome_eyebrow),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF5F3FF),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.home_welcome_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = if (keyboardStatus.isFullyReady) {
                                    "Your keyboard is active and ready to type."
                                } else {
                                    "Activate AuraType in two quick Android steps."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2DAF7),
                            )
                        }
                    }
                }
            }

            // Live Keyboard Activation Status Card
            item {
                AuraCard(
                    modifier = Modifier.animateContentSize(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val (pillText, pillBg, pillFg) = when {
                            keyboardStatus.isFullyReady -> Triple(
                                "Active",
                                statusColors.successContainer,
                                statusColors.success,
                            )
                            keyboardStatus.isEnabled -> Triple(
                                "Enabled",
                                statusColors.warningContainer,
                                statusColors.warning,
                            )
                            else -> Triple(
                                "Inactive",
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AuraIconBadge(
                                icon = if (keyboardStatus.isFullyReady) Icons.Rounded.CheckCircle else Icons.Rounded.Keyboard,
                                containerColor = pillBg,
                                iconTint = pillFg,
                                size = 40.dp,
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.home_status_section),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = when {
                                        keyboardStatus.isFullyReady -> stringResource(R.string.home_status_ready_title)
                                        keyboardStatus.isEnabled -> stringResource(R.string.home_status_enabled_title)
                                        else -> stringResource(R.string.home_status_disabled_title)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AuraStatusPill(
                                text = pillText,
                                containerColor = pillBg,
                                contentColor = pillFg,
                            )
                            IconButton(
                                onClick = onRefreshStatus,
                                modifier = Modifier.testTag("home_refresh_status_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.home_btn_refresh),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = when {
                            keyboardStatus.isFullyReady -> stringResource(R.string.home_status_ready_body)
                            keyboardStatus.isEnabled -> stringResource(R.string.home_status_enabled_body)
                            else -> stringResource(R.string.home_status_disabled_body)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (!keyboardStatus.isDefault && keyboardStatus.currentDefaultImeLabel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Current default: ${keyboardStatus.currentDefaultImeLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Real Activation Actions
                    if (!keyboardStatus.isEnabled) {
                        Button(
                            onClick = { KeyboardStatusChecker.openInputMethodSettings(context) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_enable_keyboard_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.home_btn_enable_keyboard),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { KeyboardStatusChecker.showInputMethodPicker(context) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_select_keyboard_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.home_btn_select_keyboard),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(
                                onClick = onNavigateSetup,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_open_setup_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.home_btn_open_setup),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else if (!keyboardStatus.isDefault) {
                        Button(
                            onClick = { KeyboardStatusChecker.showInputMethodPicker(context) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_select_keyboard_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.home_btn_select_keyboard),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onNavigateSetup,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_open_setup_button"),
                        ) {
                            Text(text = stringResource(R.string.home_btn_open_setup))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onNavigateSetup,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("home_try_typing_button"),
                            ) {
                                Text(text = stringResource(R.string.home_btn_try_keyboard))
                            }
                            OutlinedButton(
                                onClick = { KeyboardStatusChecker.showInputMethodPicker(context) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("home_switch_keyboard_button"),
                            ) {
                                Text(
                                    text = "Switch",
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // AI Feature Shortcuts Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AuraSectionHeader(
                        title = stringResource(R.string.home_shortcuts_section),
                        trailing = {
                            AuraStatusPill(
                                text = stringResource(R.string.home_ai_pending_badge),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                                showDot = false,
                            )
                        },
                    )
                    Text(
                        text = stringResource(R.string.home_ai_pending_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        shortcuts.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowItems.forEach { item ->
                                    AiShortcutCard(
                                        item = item,
                                        onClick = onNavigateAiSettings,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Access Settings Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AuraSectionHeader(title = stringResource(R.string.home_quick_settings_section))
                    AuraCard {
                        QuickAccessRow(
                            title = "Keyboard Setup Guide",
                            subtitle = "Enable, switch, and test AuraType",
                            icon = Icons.Rounded.Keyboard,
                            testTag = "quick_access_setup",
                            onClick = onNavigateSetup,
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        QuickAccessRow(
                            title = "Appearance & Layout",
                            subtitle = "Themes, accents, height, number row & haptics",
                            icon = Icons.Rounded.Palette,
                            testTag = "quick_access_customize",
                            onClick = onNavigateCustomize,
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        QuickAccessRow(
                            title = "AI Preferences",
                            subtitle = "Auto vs manual mode, writing tone & language",
                            icon = Icons.Rounded.AutoAwesome,
                            testTag = "quick_access_ai",
                            onClick = onNavigateAiSettings,
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        QuickAccessRow(
                            title = "Privacy & Safety",
                            subtitle = "On-device protection & password field pausing",
                            icon = Icons.Rounded.Shield,
                            testTag = "quick_access_privacy",
                            onClick = onNavigatePrivacy,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiShortcutCard(
    item: AiShortcutItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
        modifier = modifier.testTag(item.tag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AuraIconBadge(icon = item.icon, size = 38.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun QuickAccessRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AuraIconBadge(icon = icon, size = 40.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
