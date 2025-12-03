package com.example.openorders.data.model

import com.google.gson.annotations.SerializedName

data class ChatGPTResponse(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("choices")
    val choices: List<Choice>,
    
    @SerializedName("usage")
    val usage: Usage? = null
)

data class Choice(
    @SerializedName("index")
    val index: Int,
    
    @SerializedName("message")
    val message: ResponseMessage,
    
    @SerializedName("finish_reason")
    val finishReason: String
)

data class ResponseMessage(
    @SerializedName("role")
    val role: String,
    
    @SerializedName("content")
    val content: String
)

data class Usage(
    @SerializedName("prompt_tokens")
    val promptTokens: Int,
    
    @SerializedName("completion_tokens")
    val completionTokens: Int,
    
    @SerializedName("total_tokens")
    val totalTokens: Int
)

