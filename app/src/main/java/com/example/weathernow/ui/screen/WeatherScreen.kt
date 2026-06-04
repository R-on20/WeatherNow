package com.example.weathernow.ui.screen

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weathernow.data.model.City
import com.example.weathernow.data.model.CurrentWeather
import com.example.weathernow.data.model.HourlyWeather
import com.example.weathernow.ui.viewmodel.WeatherViewModel

@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {

    val state = viewModel.state
    val context = LocalContext.current

    var hasLocationPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) viewModel.loadWeatherFromDeviceLocation(context)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        viewModel.loadWeather(-1.2921, 36.8219)
    }

    when {

        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.error != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = state.error!!)
            }
        }

        state.data != null -> {

            val data = state.data!!

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F2027),
                                Color(0xFF203A43),
                                Color(0xFF2C5364)
                            )
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                item {
                    CitySelector(
                        cities = viewModel.cities,
                        onCitySelected = { viewModel.loadWeather(it.lat, it.lon) },
                        onMyLocationClick = {
                            if (hasLocationPermission) {
                                viewModel.loadWeatherFromDeviceLocation(context)
                            } else {
                                permissionLauncher.launch(
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            }
                        }
                    )
                }

                item {
                    BigCurrentWeatherCard(data.current)
                }

                item {
                    AISummaryCard(data.ai_summary)
                }

                item {
                    ForecastSection(data.hourly)
                }
            }
        }
    }
}

@Composable
fun CitySelector(
    cities: List<City>,
    onCitySelected: (City) -> Unit,
    onMyLocationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        AssistChip(
            onClick = onMyLocationClick,
            label = { Text("📍 My Location") }
        )

        cities.forEach { city ->
            AssistChip(
                onClick = { onCitySelected(city) },
                label = { Text(city.name) }
            )
        }
    }
}

@Composable
fun BigCurrentWeatherCard(current: CurrentWeather) {

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E2E)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "🌡 ${current.temperature}°C",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Feels like ${current.feels_like}°C",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                WeatherStat("Wind", "${current.wind_speed} km/h")
                WeatherStat("Humidity", "${current.humidity}%")
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WeatherIcon(current.condition_code.toIntOrNull() ?: -1)
                    Text("Condition", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun WeatherStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.Gray)
    }
}

@Composable
fun AISummaryCard(summary: String?) {
    if (summary.isNullOrEmpty()) return

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A40)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = "🤖 AI Insight",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = summary, color = Color.LightGray)
        }
    }
}
@Composable
fun ForecastSection(hourly: List<HourlyWeather>) {

    Column {

        Text(
            text = "Hourly Forecast",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        hourly.take(10).forEach {

            ForecastCard(it)

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun ForecastCard(hour: HourlyWeather) {

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C1C2B)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(hour.time, color = Color.LightGray)
                Text(
                    "${hour.temperature}°C",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("💧 ${hour.humidity}%", color = Color.LightGray)
                Text("🌬 ${hour.wind_speed} km/h", color = Color.LightGray)
            }
        }
    }
}
    @Composable
    fun WeatherIcon(conditionCode: Int) {
        val icon = when (conditionCode) {

            0 -> "☀️" // clear sky
            1 -> "🌤" // mostly clear
            2 -> "⛅" // partly cloudy
            3 -> "☁️" // cloudy
            45, 48 -> "🌫" // fog
            51, 53, 55 -> "🌦" // drizzle
            61, 63, 65 -> "🌧" // rain
            71, 73, 75 -> "❄️" // snow
            80, 81, 82 -> "🌧" // heavy rain
            95 -> "⛈" // thunderstorm

            else -> "🌡"
        }

        Text(
            text = icon,
            style = MaterialTheme.typography.displaySmall
        )
    }
