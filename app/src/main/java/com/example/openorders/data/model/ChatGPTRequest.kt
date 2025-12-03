package com.example.openorders.data.model

import com.google.gson.annotations.SerializedName

data class ChatGPTRequest(
    @SerializedName("model")
    val model: String = "gpt-4o-mini",
    
    @SerializedName("messages")
    val messages: List<Message>,
    
    @SerializedName("max_tokens")
    val maxTokens: Int = 1000
)

data class Message(
    @SerializedName("role")
    val role: String,
    
    @SerializedName("content")
    val content: List<ContentPart>
)

data class ContentPart(
    @SerializedName("type")
    val type: String, // "text" or "image_url"
    
    @SerializedName("text")
    val text: String? = null,
    
    @SerializedName("image_url")
    val imageUrl: ImageUrl? = null
)

data class ImageUrl(
    @SerializedName("url")
    val url: String
)

