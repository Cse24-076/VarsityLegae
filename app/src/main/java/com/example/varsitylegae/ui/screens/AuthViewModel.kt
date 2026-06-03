package com.example.varsitylegae.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.varsitylegae.data.AuthRepository
import com.example.varsitylegae.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Error(val message: String) : AuthUiState
    object Success : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    var uiState: AuthUiState by mutableStateOf(AuthUiState.Idle)
        private set

    val isAuthenticated: StateFlow<Boolean> = userPreferencesRepository.userPreferencesFlow
        .map { it.authToken != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState = AuthUiState.Loading
            try {
                authRepository.login(email, password)
                uiState = AuthUiState.Success
            } catch (e: HttpException) {
                uiState = when (e.code()) {
                    401, 404 -> AuthUiState.Error("Account doesn't exist.")
                    else -> AuthUiState.Error("Login failed. Please try again.")
                }
            } catch (e: IOException) {
                // If network fails, the repository already handles local fallback.
                // If we get here, it means even local fallback failed (e.g., user not found).
                uiState = AuthUiState.Error("Connection error. Using offline mode.")
            } catch (e: Exception) {
                uiState = AuthUiState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }

    fun register(name: String, surname: String, school: String, email: String, password: String, role: String) {
        viewModelScope.launch {
            uiState = AuthUiState.Loading
            try {
                authRepository.register(name, surname, school, email, password, role)
                uiState = AuthUiState.Success
            } catch (e: Exception) {
                uiState = AuthUiState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun resetUiState() {
        uiState = AuthUiState.Idle
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
