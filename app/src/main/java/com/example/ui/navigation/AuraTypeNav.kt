package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.AuraTypeSettings
import com.example.data.KeyboardActivationStatus
import com.example.ui.components.AuraTypeLogoMark
import com.example.ui.screens.AiSettingsScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.viewmodel.AuraTypeViewModel

enum class AuraDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    SETUP("setup", R.string.nav_setup, Icons.Rounded.Keyboard, Icons.Outlined.Keyboard, "nav_setup"),
    CUSTOMIZE("customize", R.string.nav_customize, Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_customize"),
    AI("ai_settings", R.string.nav_ai, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    PRIVACY("privacy", R.string.nav_privacy, Icons.Rounded.Shield, Icons.Outlined.Shield, "nav_privacy"),
}

@Composable
fun AuraTypeAppShell(
    viewModel: AuraTypeViewModel,
    settings: AuraTypeSettings,
    keyboardStatus: KeyboardActivationStatus,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        AuraDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            AuraTypeLogoMark(
                                size = 36.dp,
                                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                            )
                        },
                    ) {
                        AuraDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AuraDestination.HOME.route,
                    enterTransition = { fadeIn(tween(180)) },
                    exitTransition = { fadeOut(tween(140)) },
                    modifier = Modifier.weight(1f),
                ) {
                    composable(AuraDestination.HOME.route) {
                        HomeScreen(
                            keyboardStatus = keyboardStatus,
                            onRefreshStatus = { viewModel.refreshKeyboardStatus() },
                            onNavigateSetup = { navigateTo(AuraDestination.SETUP.route) },
                            onNavigateCustomize = { navigateTo(AuraDestination.CUSTOMIZE.route) },
                            onNavigateAiSettings = { navigateTo(AuraDestination.AI.route) },
                            onNavigatePrivacy = { navigateTo(AuraDestination.PRIVACY.route) },
                        )
                    }
                    composable(AuraDestination.SETUP.route) {
                        SetupScreen(
                            keyboardStatus = keyboardStatus,
                            onRefreshStatus = { viewModel.refreshKeyboardStatus() },
                        )
                    }
                    composable(AuraDestination.CUSTOMIZE.route) {
                        CustomizeScreen(
                            settings = settings,
                            onThemeChange = viewModel::setThemePreference,
                            onAccentChange = viewModel::setAccentPreset,
                            onCustomHexChange = viewModel::setCustomAccentHex,
                            onHeightChange = viewModel::setKeyboardHeightScale,
                            onFontSizeChange = viewModel::setKeyFontSizeSp,
                            onBordersChange = viewModel::setKeyBordersEnabled,
                            onNumberRowChange = viewModel::setNumberRowEnabled,
                            onEmojiShortcutChange = viewModel::setEmojiShortcutEnabled,
                            onKeySoundChange = viewModel::setKeySoundEnabled,
                            onVibrationChange = viewModel::setHapticFeedbackEnabled,
                        )
                    }
                    composable(AuraDestination.AI.route) {
                        AiSettingsScreen(
                            settings = settings,
                            onAutoModeChange = viewModel::setAutoGrammarMode,
                            onManualModeChange = viewModel::setManualAiFixEnabled,
                            onToneChange = viewModel::setDefaultTone,
                            onLanguageChange = viewModel::setPreferredLanguage,
                        )
                    }
                    composable(AuraDestination.PRIVACY.route) {
                        PrivacyScreen()
                    }
                }
            }
        }
    }
}
