package com.example.paryavaran_kavalu.ui.profile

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.paryavaran_kavalu.viewmodel.ProfileUiState
import com.example.paryavaran_kavalu.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val profileState by profileViewModel.uiState.collectAsState()

    androidx.compose.material3.Scaffold(
        bottomBar = {
            BottomNavigationBar(currentRoute = Screen.Profile.route) { route ->
                onNavigate(route)
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F4E2C),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFEBF6E9)
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFEBF6E9), Color(0xFFF8FCF8)))
                )
                .padding(contentPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .background(Color(0xFFCEE4D0), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("A", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF2A5F3D))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    when (profileState) {
                        is ProfileUiState.Loading -> Text("Loading profile...", color = Color.Gray)
                        is ProfileUiState.Error -> Text((profileState as ProfileUiState.Error).message, color = Color(0xFFB00020))
                        is ProfileUiState.Ready -> {
                            val profile = (profileState as ProfileUiState.Ready).profile
                            Text(profile.name, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF1B4E2E))
                            Text(profile.email, color = Color(0xFF556D58))
                        }
                    }
                }
            }
            when (profileState) {
                is ProfileUiState.Ready -> {
                    val profile = (profileState as ProfileUiState.Ready).profile
                    val badge = (profileState as ProfileUiState.Ready).badge
                    StatRow("Eco Points", profile.ecoPoints.toString())
                    StatRow("Reports Count", profile.reportsCount.toString())
                    StatRow("Badge", badge)
                }
                else -> Unit
            }
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout")
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF3A5A40))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color(0xFF19401F))
        }
    }
}
