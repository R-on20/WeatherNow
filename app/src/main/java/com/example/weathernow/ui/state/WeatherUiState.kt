package com.example.weathernow.ui.state

import com.example.weathernow.data.model.WeatherResponse

data class WeatherUiState(
    val isLoading: Boolean = false,
    val data: WeatherResponse? = null,
    val error: String? = null
)