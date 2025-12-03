package com.example.openorders.data.api

import com.example.openorders.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {
    private const val BASE_URL = "https://api.openai.com/"
    
    // API key is now loaded from local.properties for better security
    // Fallback to hardcoded key if not found in local.properties
    private val API_KEY = BuildConfig.OPENAI_API_KEY.ifEmpty {
        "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"
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $API_KEY")
                .addHeader("Content-Type", "application/json")
                .build()
            chain.proceed(request)
        }
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: ChatGPTApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatGPTApiService::class.java)
    }
}

