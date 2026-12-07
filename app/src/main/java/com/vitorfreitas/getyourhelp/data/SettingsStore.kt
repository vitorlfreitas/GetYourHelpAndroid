package com.vitorfreitas.getyourhelp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.IOException

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Light or dark colours. SYSTEM follows the phone's setting. */
enum class ThemePreference(val label: String) { SYSTEM("System default"), LIGHT("Light"), DARK("Dark") }

/**
 * One DataStore per app (file "datastore/settings.preferences_pb"). Older versions of the app kept
 * settings in SharedPreferences ("settings"); the migration copies them over once and deletes the old file.
 */
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, "settings")) }
)

/**
 * Settings that belong to this phone rather than to the account, kept with Jetpack DataStore.
 * (Account settings, such as task interests, are saved in Firestore.) DataStore reads and writes
 * the file on a background thread, so the screen never waits for the disk.
 */
class SettingsStore(context: Context, scope: CoroutineScope) {
    private val dataStore = context.applicationContext.settingsDataStore

    /** The saved theme. Null only until the file has been read, a few milliseconds after the app starts. */
    val theme: StateFlow<ThemePreference?> = dataStore.data
        // A damaged or unreadable file: use the defaults instead of crashing
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> ThemePreference.entries.firstOrNull { it.name == prefs[KEY_THEME] } ?: ThemePreference.SYSTEM }
        .stateIn(scope, SharingStarted.Eagerly, initialValue = null)

    suspend fun setTheme(value: ThemePreference) {
        dataStore.edit { it[KEY_THEME] = value.name }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme")
    }
}
