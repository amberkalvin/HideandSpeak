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
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val currentTheme: StateFlow<String> = repository.themeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Spotify Dark"
    )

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

    fun setNotificationTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.saveNotificationTime(hour, minute)
            NotificationScheduler.scheduleDailyNotification(context, hour, minute)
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
