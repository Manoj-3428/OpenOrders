package com.example.openorders.data.api

import com.example.openorders.data.model.ChatGPTRequest
import com.example.openorders.data.model.ChatGPTResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ChatGPTApiService {
    @POST("v1/chat/completions")
    suspend fun analyzeProduct(
        @Body request: ChatGPTRequest
    ): ChatGPTResponse
}

