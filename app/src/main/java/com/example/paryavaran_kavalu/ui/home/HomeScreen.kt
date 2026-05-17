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
import androidx.compose.ui.text.font.FontWeight
import com.example.paryavaran_kavalu.navigation.Screen
import com.example.paryavaran_kavalu.ui.common.BottomNavigationBar
import com.example.paryavaran_kavalu.viewmodel.HomeViewModel
import com.example.paryavaran_kavalu.ui.theme.ForestGradientStart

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
                title = { Text("Paryavaran-Kavalu", fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = ForestGradientStart,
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
                icon = { androidx.compose.material3.Icon(Icons.Default.AddCircle, contentDescription = null, tint = Color.White) },
                text = { Text("Report Waste", color = Color.White, fontWeight = FontWeight.SemiBold) },
                containerColor = Color(0xFF0F522D)
            )
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFF1F8F1), Color(0xFFE3EFE4)))
                )
                .padding(contentPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Greeting Header
                Column {
                    Text(
                        text = "Hello, ${uiState.profile?.name ?: "Eco Warrior"}!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF093028)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Eco Karma Points: ${uiState.profile?.ecoPoints ?: 0}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF237A57),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard("Reports", uiState.reportsSubmitted.toString(), Modifier.weight(1f))
                    StatCard("Pending", uiState.pendingReports.toString(), Modifier.weight(1f))
                    StatCard("Cleaned", uiState.cleanedReports.toString(), Modifier.weight(1f))
                }

                Text(
                    text = "Recent Reports",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF093028),
                    modifier = Modifier.padding(top = 8.dp)
                )

                if (uiState.recentReports.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No reports yet. Start by reporting a blackspot.", color = Color(0xFF4A634E))
                    }
                } else {
                    uiState.recentReports.take(3).forEach { report ->
                        ReportSummaryCard(report.description, report.wasteType, report.status)
                    }
                }
                
                Spacer(modifier = Modifier.height(80.dp))
            }
            
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF0F522D)
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF093028))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4A634E))
        }
    }
}

@Composable
private fun ReportSummaryCard(description: String, wasteType: String, status: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = description, 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.SemiBold, 
                    color = Color(0xFF093028),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Type: $wasteType", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4A634E))
            }
            
            Box(
                modifier = Modifier
                    .background(
                        color = if (status == "Cleaned") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (status == "Cleaned") Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }
        }
    }
}
