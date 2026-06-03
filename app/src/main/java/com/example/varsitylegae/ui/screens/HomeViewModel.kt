package com.example.varsitylegae.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.varsitylegae.data.Property
import com.example.varsitylegae.data.PropertyRepository
import com.example.varsitylegae.data.UserPreferencesRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

enum class ViewMode {
    LIST, MAP
}

class HomeViewModel(
    private val repository: PropertyRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _viewMode = MutableStateFlow(ViewMode.LIST)
    val viewMode = _viewMode.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _priceRange = MutableStateFlow(0f..10000f)
    val priceRange = _priceRange.asStateFlow()

    private val _selectedType = MutableStateFlow<String?>(null)
    val selectedType = _selectedType.asStateFlow()

    private val _selectedDate = MutableStateFlow<Long?>(null)
    val selectedDate = _selectedDate.asStateFlow()

    private val _mapCenter = MutableStateFlow(LatLng(-24.6282, 25.9231))
    val mapCenter = _mapCenter.asStateFlow()

    private val _mapZoom = MutableStateFlow(12f)
    val mapZoom = _mapZoom.asStateFlow()

    val userRole: StateFlow<String> = userPreferencesRepository.userPreferencesFlow
        .map { it.role }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Student"
        )

    val isFilterActive: StateFlow<Boolean> = combine(
        _searchQuery,
        _priceRange,
        _selectedType,
        _selectedDate
    ) { query, priceRange, type, date ->
        query.isNotBlank() || priceRange.start > 0f || priceRange.endInclusive < 10000f || type != null || date != null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val properties: StateFlow<List<Property>> = combine(
        repository.allProperties,
        _searchQuery,
        _priceRange,
        _selectedType,
        _selectedDate
    ) { properties, query, priceRange, selectedType, selectedDate ->
        properties.filter { property ->
            val matchesQuery = query.isBlank() ||
                    property.name.contains(query, ignoreCase = true) ||
                    property.address.contains(query, ignoreCase = true)
            val matchesPrice = property.price >= priceRange.start && property.price <= priceRange.endInclusive
            val matchesType = selectedType == null || property.propertyType.contains(selectedType, ignoreCase = true)
            val matchesDate = selectedDate == null || (property.availableDate != null && property.availableDate <= selectedDate)
            matchesQuery && matchesPrice && matchesType && matchesDate
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedProperties: StateFlow<List<Property>> = repository.savedProperties
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onPriceRangeChange(range: ClosedFloatingPointRange<Float>) {
        _priceRange.value = range
        viewModelScope.launch {
            userPreferencesRepository.updateAlertPreferences(range.start, range.endInclusive, _selectedType.value)
        }
    }

    fun onTypeChange(type: String?) {
        _selectedType.value = type
        viewModelScope.launch {
            userPreferencesRepository.updateAlertPreferences(_priceRange.value.start, _priceRange.value.endInclusive, type)
        }
    }

    fun onDateChange(date: Long?) {
        _selectedDate.value = date
    }

    fun toggleViewMode() {
        _viewMode.update { if (it == ViewMode.LIST) ViewMode.MAP else ViewMode.LIST }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.update { true }
            repository.refreshProperties()
            _isRefreshing.update { false }
        }
    }

    fun addProperty(property: Property) {
        viewModelScope.launch {
            val userId = userPreferencesRepository.userPreferencesFlow.first().userId
            repository.insert(property.copy(ownerId = userId))
        }
    }

    fun toggleSaveProperty(property: Property) {
        viewModelScope.launch {
            repository.update(property.copy(isSaved = !property.isSaved))
        }
    }

    fun getPropertyById(id: Int) = repository.getPropertyStream(id)

    fun updateProperty(property: Property) {
        viewModelScope.launch {
            repository.update(property)
        }
    }

    fun updateMapCamera(center: LatLng, zoom: Float) {
        _mapCenter.value = center
        _mapZoom.value = zoom
    }
}
