package com.example.outdooractivity.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@Serializable
data class GroqRequest(
    val model: String = "llama3-8b-8192",
    val messages: List<Message>,
    val response_format: ResponseFormat? = null
)

@Serializable
data class Message(
    val role: String,
    val content: String
)

@Serializable
data class ResponseFormat(
    val type: String = "json_object"
)

@Serializable
data class GroqResponse(
    val choices: List<Choice>
)

@Serializable
data class Choice(
    val message: Message
)

interface GroqApi {
    @POST("v1/chat/completions")
    suspend fun getRecommendations(
        @Header("Authorization") apiKey: String,
        @Body request: GroqRequest
    ): GroqResponse
}
