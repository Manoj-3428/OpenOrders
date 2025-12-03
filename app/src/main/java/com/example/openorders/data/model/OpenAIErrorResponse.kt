package com.example.openorders.data.model

import com.google.gson.annotations.SerializedName

data class OpenAIErrorResponse(
    @SerializedName("error")
    val error: OpenAIError
)

data class OpenAIError(
    @SerializedName("message")
    val message: String,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("code")
    val code: String?
)


