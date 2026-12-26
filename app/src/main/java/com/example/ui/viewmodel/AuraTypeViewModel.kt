package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuraTypePreferencesRepository
import com.example.data.AuraTypeSettings
import com.example.data.KeyboardActivationStatus
import com.example.data.KeyboardStatusChecker
import com.example.data.PreferredLanguage
import com.example.data.WritingTone
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuraTypeViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = AuraTypePreferencesRepository(application)

    val settings: StateFlow<AuraTypeSettings> = preferencesRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = AuraTypeSettings(),
        )

    private val _keyboardStatus = MutableStateFlow(
        KeyboardStatusChecker.checkStatus(application)
    )
    val keyboardStatus: StateFlow<KeyboardActivationStatus> = _keyboardStatus.asStateFlow()

    fun refreshKeyboardStatus() {
        _keyboardStatus.value = KeyboardStatusChecker.checkStatus(getApplication())
    }

    fun setThemePreference(value: ThemePreference) {
        viewModelScope.launch { preferencesRepository.setThemePreference(value) }
    }

    fun setAccentPreset(value: AccentPreset) {
        viewModelScope.launch { preferencesRepository.setAccentPreset(value) }
    }

    fun setCustomAccentHex(hex: Long) {
        viewModelScope.launch { preferencesRepository.setCustomAccentHex(hex) }
    }

    fun setKeyboardHeightScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setKeyboardHeightScale(scale) }
    }

    fun setKeyFontSizeSp(sizeSp: Float) {
        viewModelScope.launch { preferencesRepository.setKeyFontSizeSp(sizeSp) }
    }

    fun setKeyBordersEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeyBordersEnabled(enabled) }
    }

    fun setNumberRowEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNumberRowEnabled(enabled) }
    }

    fun setEmojiShortcutEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setEmojiShortcutEnabled(enabled) }
    }

    fun setKeySoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeySoundEnabled(enabled) }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticFeedbackEnabled(enabled) }
    }

    fun setAutoGrammarMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoGrammarMode(enabled) }
    }

    fun setManualAiFixEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setManualAiFixEnabled(enabled) }
    }

    fun setDefaultTone(tone: WritingTone) {
        viewModelScope.launch { preferencesRepository.setDefaultTone(tone) }
    }

    fun setPreferredLanguage(language: PreferredLanguage) {
        viewModelScope.launch { preferencesRepository.setPreferredLanguage(language) }
    }
}
