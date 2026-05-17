package com.example.paryavaran_kavalu.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paryavaran_kavalu.data.model.WasteReport
import com.example.paryavaran_kavalu.data.repository.AuthRepository
import com.example.paryavaran_kavalu.data.repository.ReportRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportFormState(
    val imageUri: Uri? = null,
    val description: String = "",
    val wasteType: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)

sealed class ReportUiState {
    object Idle : ReportUiState()
    object Loading : ReportUiState()
    data class Success(val message: String) : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}

class ReportViewModel : ViewModel() {
    private val _formState = MutableStateFlow(ReportFormState())
    val formState: StateFlow<ReportFormState> = _formState.asStateFlow()

    private val _uiState = MutableStateFlow<ReportUiState>(ReportUiState.Idle)
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun updateImage(uri: Uri) {
        _formState.update { it.copy(imageUri = uri) }
    }

    fun updateDescription(value: String) {
        _formState.update { it.copy(description = value) }
    }

    fun updateWasteType(value: String) {
        _formState.update { it.copy(wasteType = value) }
    }

    fun captureCurrentLocation(context: Context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            _uiState.value = ReportUiState.Error("Location permission is required")
            return
        }
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    _formState.update { it.copy(latitude = location.latitude, longitude = location.longitude) }
                    _uiState.value = ReportUiState.Idle
                } else {
                    _uiState.value = ReportUiState.Error("Unable to capture location")
                }
            }
            .addOnFailureListener {
                _uiState.value = ReportUiState.Error(it.message ?: "Unable to capture location")
            }
    }

    fun submitReport(context: Context) {
        val state = _formState.value
        if (state.imageUri == null) {
            _uiState.value = ReportUiState.Error("Please choose an image")
            return
        }
        if (state.description.isBlank() || state.wasteType.isBlank()) {
            _uiState.value = ReportUiState.Error("Please fill in all details")
            return
        }
        if (state.latitude == null || state.longitude == null) {
            _uiState.value = ReportUiState.Error("Please capture the location")
            return
        }

        _uiState.value = ReportUiState.Loading

        viewModelScope.launch {
            try {
                val userId = AuthRepository.getCurrentUserId()
                    ?: throw IllegalStateException("User is not signed in")
                val userProfile = AuthRepository.getUserProfile(userId)
                    ?: throw IllegalStateException("User profile not found")
                val imageUrl = ReportRepository.uploadReportImage(state.imageUri, context)
                val report = WasteReport(
                    userId = userId,
                    userName = userProfile.name,
                    imageUrl = imageUrl,
                    description = state.description.trim(),
                    wasteType = state.wasteType.trim(),
                    latitude = state.latitude,
                    longitude = state.longitude,
                    status = "Pending"
                )
                ReportRepository.submitReport(report)
                _uiState.value = ReportUiState.Success("Report submitted successfully")
                _formState.value = ReportFormState()
            } catch (e: Exception) {
                _uiState.value = ReportUiState.Error(e.message ?: "Failed to submit report")
            }
        }
    }
}
