package com.hideandspeak.api

data class BibleApiResponse(
    val reference: String,
    val text: String,
    val translation_id: String,
    val verses: List<BibleVerse>
)

data class BibleVerse(
    val book_id: String,
    val book_name: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)
