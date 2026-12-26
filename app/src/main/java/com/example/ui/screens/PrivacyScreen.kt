package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.KeyOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraIconBadge
import com.example.ui.components.AuraStatusPill
import com.example.ui.theme.LocalAuraStatusColors

private data class PrivacyPillar(
    val title: String,
    val body: String,
    val icon: ImageVector,
)

@Composable
fun PrivacyScreen(
    modifier: Modifier = Modifier,
) {
    val statusColors = LocalAuraStatusColors.current

    val pillars = listOf(
        PrivacyPillar(
            title = "No background keystroke streaming",
            body = "Basic typing, backspace, symbols, and word suggestions run locally on your phone without sending raw keystrokes over the network.",
            icon = Icons.Rounded.CloudOff,
        ),
        PrivacyPillar(
            title = "Explicit AI requests only",
            body = "When Gemini AI is connected, text is only sent when you tap an AI action (like AI Fix, Rewrite, or Tone) or enable an explained setting.",
            icon = Icons.Rounded.VerifiedUser,
        ),
        PrivacyPillar(
            title = "Passwords & OTPs are protected",
            body = "AuraType detects Android sensitive input flags automatically and pauses AI controls and suggestions in password, PIN, and OTP fields.",
            icon = Icons.Rounded.Lock,
        ),
        PrivacyPillar(
            title = "Zero API keys in the APK",
            body = "Private cloud credentials are never hardcoded inside AuraType. Cloud AI requests use Firebase AI Logic with App Check attestation.",
            icon = Icons.Rounded.KeyOff,
        ),
        PrivacyPillar(
            title = "No unnecessary text storage",
            body = "AuraType does not keep a cloud log or local archive of what you type in other apps.",
            icon = Icons.Rounded.DeleteSweep,
        ),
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
                        text = stringResource(R.string.privacy_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.privacy_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Hero Privacy Guarantee
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = statusColors.successContainer,
                    border = BorderStroke(1.dp, statusColors.success.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AuraIconBadge(
                                icon = Icons.Rounded.Shield,
                                containerColor = MaterialTheme.colorScheme.surface,
                                iconTint = statusColors.success,
                                size = 42.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.privacy_hero_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = statusColors.success,
                                )
                                AuraStatusPill(
                                    text = "Privacy-First Architecture",
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = statusColors.success,
                                    showDot = false,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.privacy_hero_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Policy Pillars
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.privacy_policy_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    pillars.forEachIndexed { index, pillar ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            AuraIconBadge(icon = pillar.icon, size = 38.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pillar.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pillar.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (index < pillars.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Controls Summary
            item {
                AuraCard {
                    Text(
                        text = stringResource(R.string.privacy_controls_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuraIconBadge(
                            icon = Icons.Rounded.Lock,
                            containerColor = statusColors.successContainer,
                            iconTint = statusColors.success,
                            size = 38.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.privacy_password_guard),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(R.string.privacy_password_guard_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuraIconBadge(
                            icon = Icons.Rounded.Storage,
                            size = 38.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.privacy_local_prefs),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(R.string.privacy_local_prefs_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
