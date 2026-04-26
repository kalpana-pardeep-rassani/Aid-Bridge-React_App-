package com.example.outdooractivity.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.outdooractivity.data.api.*
import com.example.outdooractivity.data.model.WeatherResponse
import com.example.outdooractivity.scoring.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory

class MoodTripViewModel : ViewModel() {

    // Do not commit API keys to source control.
    // Configure these values locally using BuildConfig, local.properties, or a secure secret manager.
    private val weatherApiKey = ""
    private val groqApiKey = ""

    private val json = Json { ignoreUnknownKeys = true }
    private val contentType = "application/json".toMediaType()

    private val weatherApi = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/")
        .addConverterFactory(json.asConverterFactory(contentType))
        .build()
        .create(WeatherApi::class.java)

    private val groqApi = Retrofit.Builder()
        .baseUrl("https://api.groq.com/openai/")
        .addConverterFactory(json.asConverterFactory(contentType))
        .build()
        .create(GroqApi::class.java)

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    fun fetchData(location: String, mood: Mood) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val weather = weatherApi.getWeather(location, apiKey = weatherApiKey)
                val rankedActivities = ScoringEngine.getRankedActivities(
                    weather.main.temp, 
                    weather.weather.firstOrNull()?.main ?: "Clear", 
                    mood
                )
                
                getAiRecommendations(weather, mood, rankedActivities)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to fetch weather: ${e.message}")
            }
        }
    }

    private suspend fun getAiRecommendations(weather: WeatherResponse, mood: Mood, scoredActivities: List<ActivityScore>) {
        val prompt = """
            User is in ${weather.name}, weather is ${weather.main.temp}°C, ${weather.weather.firstOrNull()?.description}. 
            Mood: $mood. Top activities: ${scoredActivities.take(3).joinToString { it.name }}.
            Suggest 5 specific nearby activity ideas with short reasons.
        """.trimIndent()

        try {
            val response = groqApi.getRecommendations(
                groqApiKey,
                GroqRequest(messages = listOf(Message("user", prompt)))
            )
            val aiText = response.choices.firstOrNull()?.message?.content ?: "No AI response"
            _uiState.value = UiState.Success(weather, scoredActivities, aiText)
        } catch (e: Exception) {
            // Fallback if AI fails
            _uiState.value = UiState.Success(weather, scoredActivities, "AI unavailable. Enjoy these activities!")
        }
    }
}

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(
        val weather: WeatherResponse,
        val activities: List<ActivityScore>,
        val aiRecommendation: String
    ) : UiState()
    data class Error(val message: String) : UiState()
}
