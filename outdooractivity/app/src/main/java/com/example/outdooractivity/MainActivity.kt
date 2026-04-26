package com.example.outdooractivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.outdooractivity.scoring.Mood
import com.example.outdooractivity.ui.theme.OutdoorActivityTheme
import com.example.outdooractivity.viewmodel.MoodTripViewModel
import com.example.outdooractivity.viewmodel.UiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OutdoorActivityTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MoodTripApp()
                }
            }
        }
    }
}

@Composable
fun MoodTripApp(viewModel: MoodTripViewModel = viewModel()) {
    var location by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(Mood.RELAXED) }
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 32.dp)) {
                Text(
                    text = "MoodTrip AI",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = "Your weather-aware travel companion", fontSize = 14.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Location Input
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Enter City") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { viewModel.fetchData(location, selectedMood) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mood Selector
            Text("How are you feeling?", fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Mood.values().take(3).forEach { mood ->
                    MoodChip(mood, selectedMood == mood) { selectedMood = mood }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Mood.values().takeLast(2).forEach { mood ->
                    MoodChip(mood, selectedMood == mood) { selectedMood = mood }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // UI States
            when (val state = uiState) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                is UiState.Success -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            WeatherCard(state)
                        }
                        item {
                            AiRecommendationCard(state.aiRecommendation)
                        }
                        item {
                            Text("Top Activities", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        items(state.activities) { activity ->
                            ActivityItem(activity)
                        }
                    }
                }
                is UiState.Error -> Text("Error: ${state.message}", color = Color.Red)
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Search for a city to get recommendations!")
                    }
                }
            }
        }
    }
}

@Composable
fun MoodChip(mood: Mood, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(mood.name.lowercase().capitalize()) }
    )
}

@Composable
fun WeatherCard(state: UiState.Success) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(state.weather.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("${state.weather.main.temp}°C - ${state.weather.weather.firstOrNull()?.description}", fontSize = 18.sp)
            Text("Humidity: ${state.weather.main.humidity}% | Wind: ${state.weather.wind.speed} m/s", fontSize = 12.sp)
        }
    }
}

@Composable
fun AiRecommendationCard(recommendation: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("AI Suggestion", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(recommendation, fontSize = 14.sp)
        }
    }
}

@Composable
fun ActivityItem(activity: com.example.outdooractivity.scoring.ActivityScore) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.dp)) {
                Text(activity.name, fontWeight = FontWeight.Bold)
                Text(activity.reason, fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                "${activity.score}/10",
                fontWeight = FontWeight.Bold,
                color = if (activity.score > 7) Color(0xFF4CAF50) else Color.Gray
            )
        }
    }
}
