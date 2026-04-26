package com.example.outdooractivity.data.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val main: Main,
    val weather: List<Weather>,
    val wind: Wind,
    val name: String
)

@Serializable
data class Main(
    val temp: Float,
    val humidity: Int,
    val feels_like: Float
)

@Serializable
data class Weather(
    val main: String,
    val description: String
)

@Serializable
data class Wind(
    val speed: Float
)
