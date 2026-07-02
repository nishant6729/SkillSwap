// RetrofitClient.kt
package com.example.skillswaps.ImageBackend

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.GEMINI_API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val instance: GeminiApi by lazy {
        retrofit.create(GeminiApi::class.java)
    }

    val geminiTextApi: GeminiTextApi by lazy {
        retrofit.create(GeminiTextApi::class.java)
    }
}
