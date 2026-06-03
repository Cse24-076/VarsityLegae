package com.example.varsitylegae.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.varsitylegae.data.Property
import com.example.varsitylegae.data.PropertyRepository
import com.example.varsitylegae.data.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyListingsViewModel(
    private val propertyRepository: PropertyRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val myListings: StateFlow<List<Property>> = userPreferencesRepository.userPreferencesFlow
        .flatMapLatest { preferences ->
            propertyRepository.getPropertiesByOwner(preferences.userId ?: "")
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteProperty(property: Property) {
        viewModelScope.launch {
            propertyRepository.delete(property)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.update { true }
            propertyRepository.refreshProperties()
            _isRefreshing.update { false }
        }
    }

    fun retrySync(property: Property) {
        viewModelScope.launch {
            // We can just trigger a full sync or a specific one.
            // For now, let's use the repository's sync logic.
            propertyRepository.syncPendingChanges()
        }
    }
}
