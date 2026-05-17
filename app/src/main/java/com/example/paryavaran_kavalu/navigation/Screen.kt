package com.example.paryavaran_kavalu.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Report : Screen("report")
    object Map : Screen("map")
    object Profile : Screen("profile")
}
