package com.hideandspeak.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ElevenLabsClient {
    private const val BASE_URL = "https://api.elevenlabs.io/"

    val instance: ElevenLabsApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ElevenLabsApi::class.java)
    }
}
