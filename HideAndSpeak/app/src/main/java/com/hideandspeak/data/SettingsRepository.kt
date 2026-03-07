package com.hideandspeak.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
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
        val USER_NAME_KEY = stringPreferencesKey("user_name")
        val LAST_APP_OPEN_DATE_KEY = longPreferencesKey("last_app_open_date")
        val CURRENT_STREAK_KEY = intPreferencesKey("current_streak")
        val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
        
        val ELEVENLABS_API_KEY = stringPreferencesKey("elevenlabs_api_key")
        val ELEVENLABS_VOICE_ID = stringPreferencesKey("elevenlabs_voice_id")
    }

    val themeFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[THEME_KEY] ?: "Ocean Blue"
    }

    val ttsVoiceFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TTS_VOICE_KEY]
    }

    val ttsRateFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[TTS_RATE_KEY] ?: "1.0f"
    }

    val userNameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_NAME_KEY] ?: ""
    }

    val currentStreakFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[CURRENT_STREAK_KEY] ?: 0
    }

    val elevenlabsApiKeyFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[ELEVENLABS_API_KEY] ?: ""
    }

    val elevenlabsVoiceIdFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[ELEVENLABS_VOICE_ID] ?: "JBFqnCBsd6RMkjVDRZzb" // George as default
    }

    suspend fun saveTheme(themeName: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = themeName
        }
    }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME_KEY] = name
        }
    }

    suspend fun saveElevenlabsApiKey(key: String) {
        context.dataStore.edit { preferences ->
            preferences[ELEVENLABS_API_KEY] = key
        }
    }

    suspend fun saveElevenlabsVoiceId(voiceId: String) {
        context.dataStore.edit { preferences ->
            preferences[ELEVENLABS_VOICE_ID] = voiceId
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

    val notificationsEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED_KEY] ?: true // Default enabled
    }

    suspend fun saveNotificationTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATION_HOUR_KEY] = hour
            preferences[NOTIFICATION_MINUTE_KEY] = minute
        }
    }

    suspend fun saveNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] = enabled
        }
    }

    suspend fun recordAppOpen() {
        val currentTime = System.currentTimeMillis()
        context.dataStore.edit { preferences ->
            val lastOpen = preferences[LAST_APP_OPEN_DATE_KEY] ?: 0L
            val currentStreak = preferences[CURRENT_STREAK_KEY] ?: 0
            
            if (lastOpen == 0L) {
                // First time opening
                preferences[CURRENT_STREAK_KEY] = 1
                preferences[LAST_APP_OPEN_DATE_KEY] = currentTime
                return@edit
            }
            
            val lastCalendar = java.util.Calendar.getInstance().apply { timeInMillis = lastOpen }
            val currentCalendar = java.util.Calendar.getInstance().apply { timeInMillis = currentTime }
            
            val lastDay = lastCalendar.get(java.util.Calendar.DAY_OF_YEAR)
            val lastYear = lastCalendar.get(java.util.Calendar.YEAR)
            val currentDay = currentCalendar.get(java.util.Calendar.DAY_OF_YEAR)
            val currentYear = currentCalendar.get(java.util.Calendar.YEAR)
            
            if (lastYear == currentYear && currentDay == lastDay) {
                // Same day, update timestamp but streak remains the same
                preferences[LAST_APP_OPEN_DATE_KEY] = currentTime
            } else if ((currentYear == lastYear && currentDay == lastDay + 1) || 
                       (currentYear == lastYear + 1 && lastDay == lastCalendar.getActualMaximum(java.util.Calendar.DAY_OF_YEAR) && currentDay == 1)) {
                // Consecutive day
                preferences[CURRENT_STREAK_KEY] = currentStreak + 1
                preferences[LAST_APP_OPEN_DATE_KEY] = currentTime
            } else if (currentYear > lastYear || (currentYear == lastYear && currentDay > lastDay + 1)) {
                // Streak broken
                preferences[CURRENT_STREAK_KEY] = 1
                preferences[LAST_APP_OPEN_DATE_KEY] = currentTime
            }
        }
    }
}
