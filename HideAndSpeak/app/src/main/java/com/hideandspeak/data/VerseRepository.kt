package com.hideandspeak.data

import kotlinx.coroutines.flow.Flow

class VerseRepository(val verseDao: VerseDao) {
    val allVerses: Flow<List<Verse>> = verseDao.getAllVerses()

    suspend fun insertVerse(verse: Verse) {
        verseDao.insertVerse(verse)
    }

    suspend fun updateVerse(verse: Verse) {
        verseDao.updateVerse(verse)
    }

    suspend fun deleteVerse(verse: Verse) {
        verseDao.deleteVerse(verse)
    }

    fun searchVerses(searchQuery: String): Flow<List<Verse>> {
        return verseDao.searchVerses(searchQuery)
    }
}
