package com.example.data.voice

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class FishAudioTtsRequest(
    @Json(name = "text") val text: String,
    @Json(name = "reference_id") val referenceId: String? = null,
    @Json(name = "format") val format: String = "mp3"
)

interface FishAudioApi {
    @POST("v1/tts")
    suspend fun synthesizeSpeech(
        @Header("Authorization") authorization: String,
        @Header("model") model: String = "s3-pro",
        @Body request: FishAudioTtsRequest
    ): Response<ResponseBody>
}

object FishAudioClient {
    private const val BASE_URL = "https://api.fish.audio/"

    val api: FishAudioApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val okHttp = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(FishAudioApi::class.java)
    }
}
