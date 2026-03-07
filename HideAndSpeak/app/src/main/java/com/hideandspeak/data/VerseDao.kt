package com.hideandspeak.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface VerseDao {

    // Insert a new verse; replace if it already exists
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerse(verse: Verse): Long

    // Update an existing verse (e.g., when editing text or updating lastPracticed)
    @Update
    suspend fun updateVerse(verse: Verse): Int

    // Delete a specific verse
    @Delete
    suspend fun deleteVerse(verse: Verse): Int

    // Get all verses, ordered by most recently added, excluding archived
    @Query("SELECT * FROM verses_table WHERE isArchived = 0 ORDER BY dateAdded DESC")
    fun getAllVerses(): Flow<List<Verse>>

    // Get all archived verses
    @Query("SELECT * FROM verses_table WHERE isArchived = 1 ORDER BY dateAdded DESC")
    fun getArchivedVerses(): Flow<List<Verse>>

    // Get a single verse by its ID
    @Query("SELECT * FROM verses_table WHERE id = :verseId")
    fun getVerseById(verseId: Int): Flow<Verse>
    
    // Search verses by text or reference
    @Query("SELECT * FROM verses_table WHERE text LIKE '%' || :searchQuery || '%' OR reference LIKE '%' || :searchQuery || '%'")
    fun searchVerses(searchQuery: String): Flow<List<Verse>>

    // Get all verses with daily notifications enabled
    @Query("SELECT * FROM verses_table WHERE isDailyNotificationEnabled = 1")
    suspend fun getVersesWithDailyNotificationEnabled(): List<Verse>
}
