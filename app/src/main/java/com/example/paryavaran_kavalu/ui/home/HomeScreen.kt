package com.example.paryavaran_kavalu.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.paryavaran_kavalu.navigation.Screen
import com.example.paryavaran_kavalu.ui.common.BottomNavigationBar
import com.example.paryavaran_kavalu.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    onReportClick: () -> Unit,
    onMapClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val uiState by homeViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paryavaran-Kavalu") },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0E5329),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(currentRoute = Screen.Home.route) { route ->
                when (route) {
                    Screen.Home.route -> Unit
                    Screen.Map.route -> onMapClick()
                    Screen.Profile.route -> onProfileClick()
                    else -> Unit
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onReportClick,
                icon = { androidx.compose.material3.Icon(Icons.Default.AddCircle, contentDescription = null) },
                text = { Text("Report Waste") }
            )
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFE8F6E6), Color(0xFFF7FCF8)))
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Hello ${uiState.profile?.name.orEmpty()}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF0F522D)
                )
                Text(
                    text = "Eco Karma Points: ${uiState.profile?.ecoPoints ?: 0}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF4B6A4A)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Reports", uiState.reportsSubmitted.toString(), Modifier.weight(1f))
                    StatCard("Pending", uiState.pendingReports.toString(), Modifier.weight(1f))
                    StatCard("Cleaned", uiState.cleanedReports.toString(), Modifier.weight(1f))
                }
                Text(
                    text = "Recent Reports",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF214C32)
                )
                if (uiState.recentReports.isEmpty()) {
                    Text("No reports yet. Start by reporting a blackspot.", color = Color.Gray)
                } else {
                    uiState.recentReports.take(3).forEach { report ->
                        ReportSummaryCard(report.description, report.wasteType, report.status)
                    }
                }
                Spacer(modifier = Modifier.height(80.dp))
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF6E8D73))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = Color(0xFF0F522D))
        }
    }
}

@Composable
private fun ReportSummaryCard(description: String, wasteType: String, status: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(description, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF1A3D2C))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Type: $wasteType", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4E6A54))
            Text("Status: $status", style = MaterialTheme.typography.bodySmall, color = if (status == "Cleaned") Color(0xFF2E7D32) else Color(0xFFB00020))
        }
    }
}
