package com.example.paryavaran_kavalu.data.model

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val ecoPoints: Int = 0,
    val reportsCount: Int = 0
)
