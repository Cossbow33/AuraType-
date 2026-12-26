package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.AuraTypeAppShell
import com.example.ui.theme.AuraTypeTheme
import com.example.ui.viewmodel.AuraTypeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val auraViewModel: AuraTypeViewModel = viewModel()
            val settings by auraViewModel.settings.collectAsStateWithLifecycle()
            val keyboardStatus by auraViewModel.keyboardStatus.collectAsStateWithLifecycle()

            // Re-check Android IME status whenever the user returns from Settings or the picker.
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        auraViewModel.refreshKeyboardStatus()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            AuraTypeTheme(
                themePreference = settings.themePreference,
                accentPreset = settings.accentPreset,
                customAccentHex = settings.customAccentHex,
            ) {
                AuraTypeAppShell(
                    viewModel = auraViewModel,
                    settings = settings,
                    keyboardStatus = keyboardStatus,
                )
            }
        }
    }
}
