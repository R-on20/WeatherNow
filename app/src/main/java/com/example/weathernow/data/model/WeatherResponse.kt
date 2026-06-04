package com.example.weathernow.data.model


data class WeatherResponse(
    val location: Location,
    val current: CurrentWeather,
    val hourly: List<HourlyWeather>,
    val ai_summary: String? = null

)

data class Location(
    val lat: Double,
    val lon: Double,
    val timezone: String,
    val country: String
)
data class CurrentWeather(
    val time: String,
    val temperature: Double,
    val wind_speed: Double,
    val wind_direction: Int,
    val condition_code: String,
    val icon: String,
    val humidity: Int,
    val feels_like: Double,
    val uv_index: Double,
    val wind_gust: Double
)

data class HourlyWeather(
    val time: String,
    val temperature: Double,
    val precipitation_probability: Int,
    val wind_speed: Double,
    val condition_code: String,
    val icon: String,
    val humidity: Int,
    val feels_like: Double,
    val wind_gust: Double,
    val uv_index: Double
)