Database Schema: Room Implementation (Kotlin)

Please implement the local database using Android Room. Below are the required classes and interfaces. Use Kotlin Coroutines and `Flow` for reactive data streams.

## 1. The Entity (`Verse.kt`)
Create a data class representing the `verses` table.

```kotlin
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
    val tags: String? = null      // Comma-separated tags (e.g., "Faith, Comfort")
)