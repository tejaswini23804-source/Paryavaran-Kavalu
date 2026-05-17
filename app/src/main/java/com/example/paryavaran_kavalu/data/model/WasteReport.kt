package com.example.paryavaran_kavalu.data.model

data class WasteReport(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val wasteType: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "Pending",
    val timestamp: Long = 0L,
    val cleanedBy: String = ""
)
