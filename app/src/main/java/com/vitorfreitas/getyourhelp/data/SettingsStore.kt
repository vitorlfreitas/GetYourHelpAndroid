package com.vitorfreitas.getyourhelp.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Light or dark colours. SYSTEM follows the phone's setting. */
enum class ThemePreference(val label: String) { SYSTEM("System default"), LIGHT("Light"), DARK("Dark") }

/**
 * Settings that belong to this phone rather than to the account, kept in SharedPreferences.
 * (Account settings, such as task interests, are saved in Firestore.)
 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _theme = MutableStateFlow(
        ThemePreference.entries.firstOrNull { it.name == prefs.getString(KEY_THEME, null) } ?: ThemePreference.SYSTEM
    )
    val theme: StateFlow<ThemePreference> = _theme.asStateFlow()

    fun setTheme(value: ThemePreference) {
        prefs.edit { putString(KEY_THEME, value.name) }
        _theme.value = value
    }

    private companion object {
        const val KEY_THEME = "theme"
    }
}
