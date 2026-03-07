package com.hideandspeak.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.hideandspeak.data.SettingsRepository
import com.hideandspeak.worker.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val currentTheme: StateFlow<String> = repository.themeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Ocean Blue"
    )

    val userName: StateFlow<String> = repository.userNameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val currentStreak: StateFlow<Int> = repository.currentStreakFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val elevenlabsApiKey: StateFlow<String> = repository.elevenlabsApiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val elevenlabsVoiceId: StateFlow<String> = repository.elevenlabsVoiceIdFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "JBFqnCBsd6RMkjVDRZzb"
    )

    fun recordAppOpen() {
        viewModelScope.launch {
            repository.recordAppOpen()
        }
    }

    val currentTtsVoice: StateFlow<String?> = repository.ttsVoiceFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val currentTtsRate: StateFlow<Float> = repository.ttsRateFlow
        .map { it.toFloatOrNull() ?: 1.0f }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1.0f
        )

    fun setTheme(themeName: String) {
        viewModelScope.launch {
            repository.saveTheme(themeName)
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch {
            repository.saveUserName(name)
        }
    }

    fun setElevenlabsApiKey(key: String) {
        viewModelScope.launch {
            repository.saveElevenlabsApiKey(key)
        }
    }

    fun setElevenlabsVoiceId(voiceId: String) {
        viewModelScope.launch {
            repository.saveElevenlabsVoiceId(voiceId)
        }
    }

    fun setTtsVoice(voiceName: String?) {
        viewModelScope.launch {
            repository.saveTtsVoice(voiceName)
        }
    }

    fun setTtsRate(rate: Float) {
        viewModelScope.launch {
            repository.saveTtsRate(rate.toString())
        }
    }

    val notificationHour: StateFlow<Int> = repository.notificationHourFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 9
    )

    val notificationMinute: StateFlow<Int> = repository.notificationMinuteFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val notificationsEnabled: StateFlow<Boolean> = repository.notificationsEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    fun toggleNotifications(context: Context) {
        viewModelScope.launch {
            val isEnabledNow = notificationsEnabled.value
            val newState = !isEnabledNow
            repository.saveNotificationsEnabled(newState)
            
            if (newState) {
                // Schedule with saved time
                val h = repository.notificationHourFlow.first()
                val m = repository.notificationMinuteFlow.first()
                NotificationScheduler.scheduleDailyNotification(context, h, m)
            } else {
                // Cancel worker
                androidx.work.WorkManager.getInstance(context).cancelUniqueWork("DailyVerseWork")
            }
        }
    }

    fun setNotificationTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.saveNotificationTime(hour, minute)
            if (notificationsEnabled.value) {
                NotificationScheduler.scheduleDailyNotification(context, hour, minute)
            }
        }
    }
}

class SettingsViewModelFactory(private val repository: SettingsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
