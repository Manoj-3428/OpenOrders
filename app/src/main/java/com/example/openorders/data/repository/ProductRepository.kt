package com.example.openorders.data.repository

import android.graphics.Bitmap
import android.util.Base64
import com.example.openorders.data.api.RetrofitInstance
import com.example.openorders.data.model.ChatGPTRequest
import com.example.openorders.data.model.ChatGPTResponse
import com.example.openorders.data.model.ContentPart
import com.example.openorders.data.model.ImageUrl
import com.example.openorders.data.model.Message
import com.example.openorders.data.model.OpenAIErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.ByteArrayOutputStream

class ProductRepository {
    private val api = RetrofitInstance.api
    private val gson = Gson()

    suspend fun analyzeProduct(
        textQuery: String?,
        images: List<Bitmap>?
    ): Result<ChatGPTResponse> {
        return try {
            val contentParts = mutableListOf<ContentPart>()

            // Add text instruction
            val instruction = buildString {
                append("You are a product identification assistant for an e-commerce platform. ")
                append("Analyze the provided information and identify the product with the following details:\n\n")
                append("1. Product Name/Title: [Full product name]\n")
                append("2. Brand: [Manufacturer brand]\n")
                append("3. Model/Variant: [Specific model number or variant]\n")
                append("4. Key Specifications:\n")
                append("   - RAM: [if applicable]\n")
                append("   - Storage: [internal storage]\n")
                append("   - Display: [screen size, resolution]\n")
                append("   - Camera: [rear/front camera specs]\n")
                append("   - Processor: [CPU/SoC details]\n")
                append("   - Battery: [capacity]\n")
                append("   - Operating System: [if applicable]\n")
                append("   - Other specs: [connectivity, features]\n")
                append("5. Category: [Smartphone/Laptop/Tablet/Headphones/Camera/etc.]\n")
                append("6. Available Colors: [list available color options separated by commas]\n")
                append("7. Estimated Price Range: [in Indian Rupees ₹]\n\n")
                append("IMPORTANT: Do not use asterisks (*) or bullet points (•) in your response. Use simple dashes (-) for lists.\n\n")
                append("Provide accurate information based on Indian market prices. If any information is unclear or missing, mention what additional details would help.\n\n")
                
                if (!textQuery.isNullOrBlank()) {
                    append("User's description: $textQuery")
                }
            }
            
            contentParts.add(ContentPart(type = "text", text = instruction))

            // Add images if provided
            images?.forEach { bitmap ->
                val base64Image = bitmapToBase64(bitmap)
                contentParts.add(
                    ContentPart(
                        type = "image_url",
                        imageUrl = ImageUrl(url = "data:image/jpeg;base64,$base64Image")
                    )
                )
            }

            val request = ChatGPTRequest(
                messages = listOf(
                    Message(
                        role = "user",
                        content = contentParts
                    )
                )
            )

            val response = api.analyzeProduct(request)
            Result.success(response)
        } catch (e: HttpException) {
            // Parse OpenAI error response
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = if (errorBody != null) {
                try {
                    val openAIError = gson.fromJson(errorBody, OpenAIErrorResponse::class.java)
                    when (openAIError.error.type) {
                        "insufficient_quota" -> "⚠️ API Quota Exceeded\n\n${openAIError.error.message}\n\nPlease add billing or use a different API key."
                        "invalid_api_key" -> "❌ Invalid API Key\n\nPlease check your OpenAI API key."
                        else -> "OpenAI Error: ${openAIError.error.message}"
                    }
                } catch (parseException: Exception) {
                    "API Error (${e.code()}): ${e.message()}"
                }
            } else {
                "HTTP Error ${e.code()}: ${e.message()}"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            val message = when {
                e.message?.contains("Unable to resolve host") == true -> 
                    "❌ No Internet Connection\n\nPlease check your network and try again."
                e.message?.contains("timeout") == true -> 
                    "⏱️ Request Timeout\n\nThe request took too long. Please try again."
                else -> 
                    "❌ Error: ${e.message ?: "Unknown error occurred"}"
            }
            Result.failure(Exception(message))
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }
}

