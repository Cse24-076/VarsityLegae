package com.example.varsitylegae.ui.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.varsitylegae.data.Property
import com.example.varsitylegae.data.PropertyRepository
import com.example.varsitylegae.data.UserPreferencesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PropertyDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val propertyRepository: PropertyRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val propertyId: Int = checkNotNull(savedStateHandle["propertyId"])
    
    private val _isReserving = MutableStateFlow(false)
    private val _reservationSuccess = MutableStateFlow(false)
    private val _receiptNumber = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PropertyDetailUiState> =
        combine(
            propertyRepository.getPropertyStream(propertyId).filterNotNull(),
            userPreferencesRepository.userPreferencesFlow.map { it.role },
            _isReserving,
            _reservationSuccess,
            _receiptNumber
        ) { property, role, isReserving, reservationSuccess, receipt ->
            PropertyDetailUiState(
                property = property,
                userRole = role,
                isReserving = isReserving,
                reservationSuccess = reservationSuccess,
                receiptNumber = receipt
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = PropertyDetailUiState()
        )

    fun toggleSaveProperty() {
        val property = uiState.value.property
        if (property != null) {
            viewModelScope.launch {
                propertyRepository.insert(property.copy(isSaved = !property.isSaved))
            }
        }
    }

    fun makeReservation() {
        val property = uiState.value.property ?: return
        viewModelScope.launch {
            _isReserving.value = true
            // Simulate payment/network delay
            kotlinx.coroutines.delay(2000)
            
            val receipt = "VL-${System.currentTimeMillis() % 1000000}"
            _receiptNumber.value = receipt
            
            // Update property status to Reserved
            propertyRepository.update(property.copy(status = "Reserved"))
            
            _isReserving.value = false
            _reservationSuccess.value = true
        }
    }

    fun resetReservationState() {
        _reservationSuccess.value = false
        _receiptNumber.value = null
    }
}

data class PropertyDetailUiState(
    val property: Property? = null,
    val userRole: String = "Student",
    val isReserving: Boolean = false,
    val reservationSuccess: Boolean = false,
    val receiptNumber: String? = null
)
