package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auraTypeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "auratype_preferences"
)

enum class WritingTone(val key: String, val label: String, val description: String) {
    CASUAL("casual", "Casual", "Relaxed, natural everyday phrasing"),
    FRIENDLY("friendly", "Friendly", "Warm, approachable, and conversational"),
    FORMAL("formal", "Formal", "Structured and respectful language"),
    PROFESSIONAL("professional", "Professional", "Clear, polished workplace tone"),
    CONFIDENT("confident", "Confident", "Direct, decisive, and persuasive"),
}

enum class PreferredLanguage(val key: String, val label: String) {
    EN_US("en_US", "English (US)"),
    EN_GB("en_GB", "English (UK)"),
    EN_IN("en_IN", "English (India)"),
    HINGLISH("hinglish", "Hinglish → English"),
}

data class AuraTypeSettings(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val accentPreset: AccentPreset = AccentPreset.PURPLE,
    val customAccentHex: Long = 0xFF7C3AEDL,
    val keyboardHeightScale: Float = 1.0f, // 0.85f .. 1.25f
    val keyFontSizeSp: Float = 19f,         // 15f .. 23f
    val keyBordersEnabled: Boolean = true,
    val numberRowEnabled: Boolean = true,
    val emojiShortcutEnabled: Boolean = true,
    val keySoundEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val autoGrammarMode: Boolean = true,
    val manualAiFixEnabled: Boolean = true,
    val defaultTone: WritingTone = WritingTone.PROFESSIONAL,
    val preferredLanguage: PreferredLanguage = PreferredLanguage.EN_IN,
)

class AuraTypePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val ACCENT = stringPreferencesKey("accent_preset")
        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val HEIGHT_SCALE = floatPreferencesKey("keyboard_height_scale")
        val FONT_SIZE_SP = floatPreferencesKey("key_font_size_sp")
        val KEY_BORDERS = booleanPreferencesKey("key_borders_enabled")
        val NUMBER_ROW = booleanPreferencesKey("number_row_enabled")
        val EMOJI_SHORTCUT = booleanPreferencesKey("emoji_shortcut_enabled")
        val KEY_SOUND = booleanPreferencesKey("key_sound_enabled")
        val HAPTICS = booleanPreferencesKey("haptic_feedback_enabled")
        val AUTO_GRAMMAR = booleanPreferencesKey("auto_grammar_mode")
        val MANUAL_AI_FIX = booleanPreferencesKey("manual_ai_fix_enabled")
        val DEFAULT_TONE = stringPreferencesKey("default_tone")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
    }

    val settingsFlow: Flow<AuraTypeSettings> = context.auraTypeDataStore.data.map { prefs ->
        val themeKey = prefs[Keys.THEME] ?: ThemePreference.SYSTEM.key
        val accentKey = prefs[Keys.ACCENT] ?: AccentPreset.PURPLE.key
        val toneKey = prefs[Keys.DEFAULT_TONE] ?: WritingTone.PROFESSIONAL.key
        val langKey = prefs[Keys.PREFERRED_LANGUAGE] ?: PreferredLanguage.EN_IN.key

        AuraTypeSettings(
            themePreference = ThemePreference.entries.firstOrNull { it.key == themeKey }
                ?: ThemePreference.SYSTEM,
            accentPreset = AccentPreset.entries.firstOrNull { it.key == accentKey }
                ?: AccentPreset.PURPLE,
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: 0xFF7C3AEDL,
            keyboardHeightScale = (prefs[Keys.HEIGHT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            keyFontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 19f).coerceIn(15f, 23f),
            keyBordersEnabled = prefs[Keys.KEY_BORDERS] ?: true,
            numberRowEnabled = prefs[Keys.NUMBER_ROW] ?: true,
            emojiShortcutEnabled = prefs[Keys.EMOJI_SHORTCUT] ?: true,
            keySoundEnabled = prefs[Keys.KEY_SOUND] ?: false,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
            autoGrammarMode = prefs[Keys.AUTO_GRAMMAR] ?: true,
            manualAiFixEnabled = prefs[Keys.MANUAL_AI_FIX] ?: true,
            defaultTone = WritingTone.entries.firstOrNull { it.key == toneKey }
                ?: WritingTone.PROFESSIONAL,
            preferredLanguage = PreferredLanguage.entries.firstOrNull { it.key == langKey }
                ?: PreferredLanguage.EN_IN,
        )
    }

    suspend fun setThemePreference(value: ThemePreference) {
        context.auraTypeDataStore.edit { it[Keys.THEME] = value.key }
    }

    suspend fun setAccentPreset(value: AccentPreset) {
        context.auraTypeDataStore.edit { it[Keys.ACCENT] = value.key }
    }

    suspend fun setCustomAccentHex(hex: Long) {
        context.auraTypeDataStore.edit {
            it[Keys.CUSTOM_ACCENT_HEX] = hex
            it[Keys.ACCENT] = AccentPreset.CUSTOM.key
        }
    }

    suspend fun setKeyboardHeightScale(scale: Float) {
        context.auraTypeDataStore.edit { it[Keys.HEIGHT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setKeyFontSizeSp(sizeSp: Float) {
        context.auraTypeDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(15f, 23f) }
    }

    suspend fun setKeyBordersEnabled(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.KEY_BORDERS] = enabled }
    }

    suspend fun setNumberRowEnabled(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.NUMBER_ROW] = enabled }
    }

    suspend fun setEmojiShortcutEnabled(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.EMOJI_SHORTCUT] = enabled }
    }

    suspend fun setKeySoundEnabled(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.KEY_SOUND] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setAutoGrammarMode(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.AUTO_GRAMMAR] = enabled }
    }

    suspend fun setManualAiFixEnabled(enabled: Boolean) {
        context.auraTypeDataStore.edit { it[Keys.MANUAL_AI_FIX] = enabled }
    }

    suspend fun setDefaultTone(tone: WritingTone) {
        context.auraTypeDataStore.edit { it[Keys.DEFAULT_TONE] = tone.key }
    }

    suspend fun setPreferredLanguage(language: PreferredLanguage) {
        context.auraTypeDataStore.edit { it[Keys.PREFERRED_LANGUAGE] = language.key }
    }
}
