package com.example.paryavaran_kavalu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paryavaran_kavalu.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
    data class Ready(val profile: com.example.paryavaran_kavalu.data.model.UserProfile, val badge: String) : ProfileUiState()
}

class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.value = ProfileUiState.Loading
        viewModelScope.launch {
            try {
                val userId = AuthRepository.getCurrentUserId()
                if (userId == null) {
                    _uiState.value = ProfileUiState.Error("Please login first")
                    return@launch
                }
                val profile = AuthRepository.getUserProfile(userId)
                if (profile == null) {
                    _uiState.value = ProfileUiState.Error("Profile not found")
                    return@launch
                }
                val badge = when {
                    profile.ecoPoints >= 200 -> "Eco Champion"
                    profile.ecoPoints >= 100 -> "Green Hero"
                    else -> "Community Steward"
                }
                _uiState.value = ProfileUiState.Ready(profile, badge)
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(e.message ?: "Unable to load profile")
            }
        }
    }
}
