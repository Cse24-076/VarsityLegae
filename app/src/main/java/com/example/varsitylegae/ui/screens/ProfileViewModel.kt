package com.example.varsitylegae.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.varsitylegae.data.PropertyRepository
import com.example.varsitylegae.data.UserPreferences
import com.example.varsitylegae.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> =
        userPreferencesRepository.userPreferencesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val unsyncedCount: StateFlow<Int> = propertyRepository.unsyncedCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun updateName(name: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateName(name)
        }
    }

    fun updateSurname(surname: String?) {
        viewModelScope.launch {
            userPreferencesRepository.updateSurname(surname)
        }
    }

    fun updateSchool(school: String?) {
        viewModelScope.launch {
            userPreferencesRepository.updateSchool(school)
        }
    }

    fun updateEmail(email: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateEmail(email)
        }
    }

    fun syncAll() {
        viewModelScope.launch {
            propertyRepository.syncPendingChanges()
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferencesRepository.clearAuthData()
            propertyRepository.clearLocalData()
        }
    }
}
