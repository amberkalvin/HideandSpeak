package com.hideandspeak.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hideandspeak.data.Verse
import com.hideandspeak.data.VerseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VerseViewModel(private val repository: VerseRepository) : ViewModel() {

    val allVerses: StateFlow<List<Verse>> = repository.allVerses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val archivedVerses: StateFlow<List<Verse>> = repository.verseDao.getArchivedVerses().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun insertVerse(verse: Verse) {
        viewModelScope.launch {
            repository.insertVerse(verse)
        }
    }

    fun updateVerse(verse: Verse) {
        viewModelScope.launch {
            repository.updateVerse(verse)
        }
    }

    fun archiveVerse(verse: Verse) {
        viewModelScope.launch {
            repository.updateVerse(verse.copy(isArchived = true))
        }
    }

    fun unarchiveVerse(verse: Verse) {
        viewModelScope.launch {
            repository.updateVerse(verse.copy(isArchived = false))
        }
    }

    fun toggleDailyNotification(verse: Verse) {
        viewModelScope.launch {
            repository.updateVerse(verse.copy(isDailyNotificationEnabled = !verse.isDailyNotificationEnabled))
        }
    }

    fun deleteVerse(verse: Verse) {
        viewModelScope.launch {
            repository.deleteVerse(verse)
        }
    }
}

class VerseViewModelFactory(private val repository: VerseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VerseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VerseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
