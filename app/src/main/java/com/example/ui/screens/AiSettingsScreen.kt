package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AuraTypeSettings
import com.example.data.PreferredLanguage
import com.example.data.WritingTone
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraIconBadge
import com.example.ui.components.AuraStatusPill
import com.example.ui.components.AuraSwitchRow

private data class AiCapability(
    val title: String,
    val description: String,
    val icon: ImageVector,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSettingsScreen(
    settings: AuraTypeSettings,
    onAutoModeChange: (Boolean) -> Unit,
    onManualModeChange: (Boolean) -> Unit,
    onToneChange: (WritingTone) -> Unit,
    onLanguageChange: (PreferredLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val capabilities = listOf(
        AiCapability("Grammar & Spelling Fix", "Corrects grammar, punctuation, and sentence flow.", Icons.Rounded.Spellcheck),
        AiCapability("Natural Rewrite", "Rephrases sentences clearly while keeping your meaning.", Icons.Rounded.EditNote),
        AiCapability("Professional Mode", "Turns casual drafts into workplace-ready English.", Icons.Rounded.WorkOutline),
        AiCapability("Tone Changer", "Switch between Casual, Friendly, Formal, Professional & Confident.", Icons.Rounded.Tune),
        AiCapability("Hinglish → English", "Converts Hindi/Hinglish phrases into natural English.", Icons.Rounded.Translate),
        AiCapability("Vocabulary Booster", "Suggests sharper words with short helpful explanations.", Icons.AutoMirrored.Rounded.MenuBook),
    )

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
                        text = stringResource(R.string.ai_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.ai_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Honest Gemini Connection Notice
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AuraIconBadge(
                                icon = Icons.Rounded.Info,
                                containerColor = MaterialTheme.colorScheme.surface,
                                iconTint = MaterialTheme.colorScheme.primary,
                                size = 36.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.ai_connection_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                AuraStatusPill(
                                    text = "Firebase AI Logic Pending",
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    showDot = true,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.ai_connection_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Assistance Mode Toggles
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.ai_mode_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AuraSwitchRow(
                        title = stringResource(R.string.ai_auto_mode_title),
                        subtitle = stringResource(R.string.ai_auto_mode_desc),
                        checked = settings.autoGrammarMode,
                        icon = Icons.Rounded.AutoAwesome,
                        testTag = "toggle_auto_grammar",
                        onCheckedChange = onAutoModeChange,
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    AuraSwitchRow(
                        title = stringResource(R.string.ai_manual_mode_title),
                        subtitle = stringResource(R.string.ai_manual_mode_desc),
                        checked = settings.manualAiFixEnabled,
                        icon = Icons.Rounded.TouchApp,
                        testTag = "toggle_manual_ai_fix",
                        onCheckedChange = onManualModeChange,
                    )
                }
            }

            // Default Writing Tone
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.ai_tone_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = settings.defaultTone.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WritingTone.entries.forEach { tone ->
                            FilterChip(
                                selected = settings.defaultTone == tone,
                                onClick = { onToneChange(tone) },
                                label = { Text(tone.label) },
                                modifier = Modifier.testTag("tone_${tone.key}"),
                            )
                        }
                    }
                }
            }

            // Preferred Language
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.ai_language_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreferredLanguage.entries.forEach { language ->
                            FilterChip(
                                selected = settings.preferredLanguage == language,
                                onClick = { onLanguageChange(language) },
                                label = { Text(language.label) },
                                modifier = Modifier.testTag("lang_${language.key}"),
                            )
                        }
                    }
                }
            }

            // Capabilities Summary
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.ai_features_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    capabilities.forEachIndexed { index, cap ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AuraIconBadge(icon = cap.icon, size = 38.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cap.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = cap.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (index < capabilities.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
