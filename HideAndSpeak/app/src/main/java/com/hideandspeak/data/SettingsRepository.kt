package com.hideandspeak.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val THEME_KEY = stringPreferencesKey("theme")
        val TTS_VOICE_KEY = stringPreferencesKey("tts_voice")
        val TTS_RATE_KEY = stringPreferencesKey("tts_rate")
        val NOTIFICATION_HOUR_KEY = intPreferencesKey("notification_hour")
        val NOTIFICATION_MINUTE_KEY = intPreferencesKey("notification_minute")
    }

    val themeFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[THEME_KEY] ?: "Spotify Dark"
    }

    val ttsVoiceFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TTS_VOICE_KEY]
    }

    val ttsRateFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[TTS_RATE_KEY] ?: "1.0f"
    }

    suspend fun saveTheme(themeName: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = themeName
        }
    }

    suspend fun saveTtsVoice(voiceName: String?) {
        context.dataStore.edit { preferences ->
            if (voiceName == null) {
                preferences.remove(TTS_VOICE_KEY)
            } else {
                preferences[TTS_VOICE_KEY] = voiceName
            }
        }
    }

    suspend fun saveTtsRate(rateString: String) {
        context.dataStore.edit { preferences ->
            preferences[TTS_RATE_KEY] = rateString
        }
    }

    val notificationHourFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATION_HOUR_KEY] ?: 9 // Default 9 AM
    }

    val notificationMinuteFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATION_MINUTE_KEY] ?: 0 // Default 00 minutes
    }

    suspend fun saveNotificationTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATION_HOUR_KEY] = hour
            preferences[NOTIFICATION_MINUTE_KEY] = minute
        }
    }
}
