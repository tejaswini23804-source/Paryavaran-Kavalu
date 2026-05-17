package com.example.paryavaran_kavalu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.paryavaran_kavalu.firebase.FirebaseProvider
import com.example.paryavaran_kavalu.navigation.AppNavGraph
import com.example.paryavaran_kavalu.ui.theme.ParyavarankavaluTheme
import com.example.paryavaran_kavalu.viewmodel.AuthViewModel
import com.example.paryavaran_kavalu.viewmodel.HomeViewModel
import com.example.paryavaran_kavalu.viewmodel.MapViewModel
import com.example.paryavaran_kavalu.viewmodel.ProfileViewModel
import com.example.paryavaran_kavalu.viewmodel.ReportViewModel

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private val reportViewModel: ReportViewModel by viewModels()
    private val mapViewModel: MapViewModel by viewModels()
    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseProvider.initialize(this)

        setContent {
            ParyavarankavaluTheme {
                AppNavGraph(
                    authViewModel = authViewModel,
                    homeViewModel = homeViewModel,
                    reportViewModel = reportViewModel,
                    mapViewModel = mapViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
