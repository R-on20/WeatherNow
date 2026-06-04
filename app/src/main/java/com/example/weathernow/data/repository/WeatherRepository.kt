package com.example.weathernow.data.repository


import com.example.weathernow.di.RetrofitInstance

class WeatherRepository {

    private val api = RetrofitInstance.api

    suspend fun getWeather(
        lat: Double,
        lon: Double,
        days: Int = 7,
        ai: Boolean = false,
        units: String = "metric",
        lang: String = "en"
    ) = api.getWeather(lat, lon, days, units, lang)
}