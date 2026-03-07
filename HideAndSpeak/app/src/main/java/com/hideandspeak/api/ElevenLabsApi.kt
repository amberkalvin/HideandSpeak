package com.hideandspeak.api

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming
import okhttp3.ResponseBody
import retrofit2.Response

data class VoiceSettings(
    val stability: Double = 0.5,
    val similarity_boost: Double = 0.75,
    val style: Double = 0.0,
    val use_speaker_boost: Boolean = true
)

data class TtsRequest(
    val text: String,
    val model_id: String = "eleven_multilingual_v2",
    val voice_settings: VoiceSettings = VoiceSettings()
)

interface ElevenLabsApi {
    @Streaming
    @POST("v1/text-to-speech/{voice_id}?output_format=mp3_44100_128")
    suspend fun textToSpeech(
        @Header("xi-api-key") apiKey: String,
        @Path("voice_id") voiceId: String,
        @Body request: TtsRequest
    ): Response<ResponseBody>
}
