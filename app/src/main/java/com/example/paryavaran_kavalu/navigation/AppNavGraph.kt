package com.example.paryavaran_kavalu.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.paryavaran_kavalu.ui.auth.LoginScreen
import com.example.paryavaran_kavalu.ui.auth.RegisterScreen
import com.example.paryavaran_kavalu.ui.common.SplashScreen
import com.example.paryavaran_kavalu.ui.home.HomeScreen
import com.example.paryavaran_kavalu.ui.map.MapScreen
import com.example.paryavaran_kavalu.ui.profile.ProfileScreen
import com.example.paryavaran_kavalu.ui.report.ReportScreen
import com.example.paryavaran_kavalu.viewmodel.AuthViewModel
import com.example.paryavaran_kavalu.viewmodel.HomeViewModel
import com.example.paryavaran_kavalu.viewmodel.MapViewModel
import com.example.paryavaran_kavalu.viewmodel.ProfileViewModel
import com.example.paryavaran_kavalu.viewmodel.ReportViewModel

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    reportViewModel: ReportViewModel,
    mapViewModel: MapViewModel,
    profileViewModel: ProfileViewModel
) {
    val navController = rememberNavController()
    val sessionState = authViewModel.sessionState.collectAsState()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            val isSignedIn = sessionState.value
            LaunchedEffect(isSignedIn) {
                if (isSignedIn) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                } else {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
            SplashScreen()
        }
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onCreateAccount = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegistered = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                homeViewModel = homeViewModel,
                onReportClick = { navController.navigate(Screen.Report.route) },
                onMapClick = { navController.navigate(Screen.Map.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(Screen.Map.route) {
            MapScreen(
                mapViewModel = mapViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                profileViewModel = profileViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Report.route) {
            ReportScreen(
                reportViewModel = reportViewModel,
                onReportSubmitted = {
                    navController.popBackStack()
                    homeViewModel.refreshHomeData()
                    mapViewModel.refreshReports()
                }
            )
        }
    }
}
