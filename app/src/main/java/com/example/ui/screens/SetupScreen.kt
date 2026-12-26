package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KeyboardActivationStatus
import com.example.data.KeyboardStatusChecker
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraStatusPill
import com.example.ui.theme.LocalAuraStatusColors

@Composable
fun SetupScreen(
    keyboardStatus: KeyboardActivationStatus,
    onRefreshStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val statusColors = LocalAuraStatusColors.current
    var practiceText by remember { mutableStateOf("") }
    var launchError by remember { mutableStateOf<String?>(null) }

    val completedSteps = (if (keyboardStatus.isEnabled) 1 else 0) +
        (if (keyboardStatus.isDefault) 1 else 0)
    val progress = completedSteps / 2f

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.setup_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.setup_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onRefreshStatus,
                        modifier = Modifier.testTag("setup_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.home_btn_refresh),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Progress Bar Card
            item {
                AuraCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (keyboardStatus.isFullyReady) {
                                "Setup complete"
                            } else {
                                "Step ${completedSteps + 1} of 2"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        AuraStatusPill(
                            text = if (keyboardStatus.isFullyReady) "Ready" else "$completedSteps / 2 done",
                            containerColor = if (keyboardStatus.isFullyReady) {
                                statusColors.successContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (keyboardStatus.isFullyReady) {
                                statusColors.success
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (keyboardStatus.isFullyReady) {
                            statusColors.success
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.setup_refresh_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Error notice if intent couldn't launch
            if (launchError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = statusColors.warningContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = launchError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColors.warning,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            // Step 1: Enable in Settings
            item {
                SetupStepCard(
                    stepNumber = 1,
                    title = stringResource(R.string.setup_step_1_title),
                    description = if (keyboardStatus.isEnabled) {
                        stringResource(R.string.setup_step_1_done)
                    } else {
                        stringResource(R.string.setup_step_1_body)
                    },
                    isDone = keyboardStatus.isEnabled,
                    isActive = !keyboardStatus.isEnabled,
                    ctaText = if (keyboardStatus.isEnabled) "Review Settings" else stringResource(R.string.setup_step_1_cta),
                    ctaIcon = Icons.Rounded.Settings,
                    ctaTag = "setup_step_1_button",
                    onCtaClick = {
                        val opened = KeyboardStatusChecker.openInputMethodSettings(context)
                        launchError = if (opened) null else context.getString(R.string.setup_settings_error)
                    },
                )
            }

            // Step 2: Select as Default
            item {
                SetupStepCard(
                    stepNumber = 2,
                    title = stringResource(R.string.setup_step_2_title),
                    description = if (keyboardStatus.isDefault) {
                        stringResource(R.string.setup_step_2_done)
                    } else {
                        stringResource(R.string.setup_step_2_body)
                    },
                    isDone = keyboardStatus.isDefault,
                    isActive = keyboardStatus.isEnabled && !keyboardStatus.isDefault,
                    ctaText = if (keyboardStatus.isDefault) "Switch Keyboard" else stringResource(R.string.setup_step_2_cta),
                    ctaIcon = Icons.Rounded.SwapHoriz,
                    ctaTag = "setup_step_2_button",
                    ctaEnabled = keyboardStatus.isEnabled,
                    onCtaClick = {
                        val shown = KeyboardStatusChecker.showInputMethodPicker(context)
                        launchError = if (shown) null else context.getString(R.string.setup_settings_error)
                    },
                )
            }

            // Step 3: Live Test Field
            item {
                AuraCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.setup_step_3_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.setup_step_3_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = practiceText,
                        onValueChange = { practiceText = it },
                        label = { Text(stringResource(R.string.setup_test_label)) },
                        placeholder = { Text(stringResource(R.string.setup_test_placeholder)) },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineStrongOrDefault(),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_test_text_field"),
                    )
                    if (practiceText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${practiceText.length} characters typed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = { practiceText = "" },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            // Privacy Reassurance Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.setup_privacy_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupStepCard(
    stepNumber: Int,
    title: String,
    description: String,
    isDone: Boolean,
    isActive: Boolean,
    ctaText: String,
    ctaIcon: androidx.compose.ui.graphics.vector.ImageVector,
    ctaTag: String,
    ctaEnabled: Boolean = true,
    onCtaClick: () -> Unit,
) {
    val statusColors = LocalAuraStatusColors.current
    val borderColor by animateColorAsState(
        targetValue = when {
            isDone -> statusColors.success.copy(alpha = 0.4f)
            isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.outline
        },
        label = "stepBorder",
    )

    AuraCard(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDone -> statusColors.success
                                isActive -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            text = "$stepNumber",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            AuraStatusPill(
                text = when {
                    isDone -> stringResource(R.string.setup_status_pill_done)
                    isActive -> stringResource(R.string.setup_status_pill_next)
                    else -> stringResource(R.string.setup_status_pill_waiting)
                },
                containerColor = when {
                    isDone -> statusColors.successContainer
                    isActive -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                contentColor = when {
                    isDone -> statusColors.success
                    isActive -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                showDot = false,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (isActive) {
            Button(
                onClick = onCtaClick,
                enabled = ctaEnabled,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(ctaTag),
            ) {
                Icon(imageVector = ctaIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = ctaText, style = MaterialTheme.typography.labelLarge)
            }
        } else {
            OutlinedButton(
                onClick = onCtaClick,
                enabled = ctaEnabled,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(ctaTag),
            ) {
                Icon(imageVector = ctaIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = ctaText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun androidx.compose.material3.ColorScheme.outlineStrongOrDefault() = outlineVariant
