package com.hideandspeak.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BibleApiService {
    // Example: https://bible-api.com/john 3:16?translation=kjv
    @GET("{reference}")
    suspend fun getVerse(
        @Path("reference") reference: String,
        @Query("translation") translation: String = "almeida" // Let's use standard default, user can override but API has specific translation IDs
    ): BibleApiResponse
}
