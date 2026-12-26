package com.example.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.example.keyboard.AuraTypeInputMethodService

data class KeyboardActivationStatus(
    val isEnabled: Boolean = false,
    val isDefault: Boolean = false,
    val currentDefaultImeLabel: String = "",
) {
    val isFullyReady: Boolean get() = isEnabled && isDefault
}

object KeyboardStatusChecker {

    fun checkStatus(context: Context): KeyboardActivationStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return KeyboardActivationStatus()

        val ourPackage = context.packageName
        val ourComponent = ComponentName(context, AuraTypeInputMethodService::class.java)
        val ourIdShort = ourComponent.flattenToShortString()
        val ourIdFull = ourComponent.flattenToString()

        val enabledList = imm.enabledInputMethodList
        val isEnabled = enabledList.any { info ->
            info.packageName == ourPackage ||
                info.id.equals(ourIdShort, ignoreCase = true) ||
                info.id.equals(ourIdFull, ignoreCase = true)
        }

        val defaultImeId = runCatching {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            )
        }.getOrNull().orEmpty()

        val isDefault = defaultImeId.equals(ourIdShort, ignoreCase = true) ||
            defaultImeId.equals(ourIdFull, ignoreCase = true) ||
            defaultImeId.startsWith("$ourPackage/", ignoreCase = true)

        val defaultLabel = enabledList
            .firstOrNull { it.id == defaultImeId }
            ?.loadLabel(context.packageManager)
            ?.toString()
            .orEmpty()

        return KeyboardActivationStatus(
            isEnabled = isEnabled,
            isDefault = isDefault,
            currentDefaultImeLabel = defaultLabel,
        )
    }

    /**
     * Launches Android's official Input Method settings page where users can enable AuraType.
     * Returns true if the settings screen was successfully opened.
     */
    fun openInputMethodSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    /**
     * Opens the official Android keyboard switcher dialog so users can choose AuraType.
     */
    fun showInputMethodPicker(context: Context): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return false
        return try {
            imm.showInputMethodPicker()
            true
        } catch (_: Exception) {
            false
        }
    }
}
