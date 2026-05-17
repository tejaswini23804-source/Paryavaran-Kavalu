package com.example.paryavaran_kavalu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paryavaran_kavalu.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _sessionState = MutableStateFlow(AuthRepository.isSignedIn())
    val sessionState: StateFlow<Boolean> = _sessionState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthUiState.Error("Please enter email and password")
            return
        }
        _authState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                AuthRepository.login(email, password)
                _authState.value = AuthUiState.Success
                _sessionState.value = true
            } catch (e: Exception) {
                _authState.value = AuthUiState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthUiState.Error("Please complete all fields")
            return
        }
        _authState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                AuthRepository.register(name, email, password)
                _authState.value = AuthUiState.Success
                _sessionState.value = true
            } catch (e: Exception) {
                _authState.value = AuthUiState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun logout() {
        AuthRepository.logout()
        _sessionState.value = false
        _authState.value = AuthUiState.Idle
    }
}
