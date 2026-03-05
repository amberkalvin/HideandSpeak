package com.hideandspeak.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "verses_table")
data class Verse(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val reference: String,        // e.g., "Philippians 4:13"
    val text: String,             // The actual scripture text
    val translation: String,      // e.g., "ESV", "NIV", "KJV"
    val dateAdded: Long = System.currentTimeMillis(),
    val lastPracticed: Long? = null, // Timestamp for Spaced Repetition System
    val tags: String? = null,     // Comma-separated tags (e.g., "Faith, Comfort")
    val isArchived: Boolean = false, // Track whether a verse is archived
    val isDailyNotificationEnabled: Boolean = false // Toggle for daily verse study reminders
)
