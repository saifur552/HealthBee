package com.example.healthbee.networking

import com.example.healthbee.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenRouterApiService {

    @POST("api/v1/chat/completions")
    suspend fun getChatCompletion(
        @Header("Authorization") apiKey: String = "Bearer ${BuildConfig.OPENROUTER_API_KEY}",
        @Body request: ChatRequest
    ): Response<ChatResponse>

    companion object {
        private const val BASE_URL = "https://openrouter.ai/"

        fun create(): OpenRouterApiService {
            val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
            val client = OkHttpClient.Builder().addInterceptor(logger).build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenRouterApiService::class.java)
        }
    }
}