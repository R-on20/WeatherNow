package com.example.weathernow.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathernow.data.model.City
import com.example.weathernow.data.repository.WeatherRepository
import com.example.weathernow.location.LocationProvider
import com.example.weathernow.ui.state.WeatherUiState
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    var state by mutableStateOf(WeatherUiState())
        private set

    val cities = listOf(
        City("Nairobi", -1.2921, 36.8219),
        City("Mombasa", -4.0435, 39.6682),
        City("Kisumu", -0.0917, 34.7680)
    )

    fun loadWeather(
        lat: Double,
        lon: Double,
        days: Int = 7,
        ai: Boolean = true,
        units: String = "metric",
        lang: String = "en"
    ) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)

            try {
                val response = repository.getWeather(lat, lon, days, ai, units, lang)

                state = state.copy(
                    isLoading = false,
                    data = response
                )

            } catch (e: Exception) {
                e.printStackTrace()
                state = state.copy(
                    isLoading = false,
                    error = "Unable to load weather"
                )
            }
        }
    }

    fun loadWeatherFromDeviceLocation(context: android.content.Context) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)

            try {
                val locationProvider = LocationProvider(context)

                val location = locationProvider.getCurrentLocation()

                if (location == null) {
                    state = state.copy(
                        isLoading = false,
                        error = "Couldn't get device location"
                    )
                    return@launch
                }

                val (lat, lon) = location

                val response = repository.getWeather(lat, lon)

                state = state.copy(
                    isLoading = false,
                    data = response
                )

            } catch (e: Exception) {
                e.printStackTrace()
                state = state.copy(
                    isLoading = false,
                    error = "Unable to load weather"
                )
            }
        }
    }
}