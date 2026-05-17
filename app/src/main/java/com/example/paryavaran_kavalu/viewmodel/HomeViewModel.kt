package com.example.paryavaran_kavalu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paryavaran_kavalu.data.model.UserProfile
import com.example.paryavaran_kavalu.data.model.WasteReport
import com.example.paryavaran_kavalu.data.repository.AuthRepository
import com.example.paryavaran_kavalu.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val profile: UserProfile? = null,
    val reportsSubmitted: Int = 0,
    val pendingReports: Int = 0,
    val cleanedReports: Int = 0,
    val recentReports: List<WasteReport> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refreshHomeData()
    }

    fun refreshHomeData() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val userId = AuthRepository.getCurrentUserId()
                if (userId == null) {
                    _uiState.value = HomeUiState(errorMessage = "Please login to view your dashboard")
                    return@launch
                }
                val profile = AuthRepository.getUserProfile(userId)
                val reports = ReportRepository.getReportsForUser(userId)
                val pending = reports.count { it.status != "Cleaned" }
                val cleaned = reports.count { it.status == "Cleaned" }
                _uiState.value = HomeUiState(
                    profile = profile,
                    reportsSubmitted = reports.size,
                    pendingReports = pending,
                    cleanedReports = cleaned,
                    recentReports = reports.sortedByDescending { it.timestamp }.take(3),
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState(errorMessage = e.message ?: "Failed to load dashboard")
            }
        }
    }
}
