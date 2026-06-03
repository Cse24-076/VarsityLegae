package com.example.varsitylegae.data

import android.content.Context
import androidx.work.WorkManager
import com.example.varsitylegae.network.PropertyApiService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

class PropertyRepositoryTest {

    private lateinit var propertyDao: PropertyDao
    private lateinit var apiService: PropertyApiService
    private lateinit var userPrefs: UserPreferencesRepository
    private lateinit var context: Context
    private lateinit var workManager: WorkManager
    private lateinit var repository: PropertyRepository

    @Before
    fun setup() {
        propertyDao = mock(PropertyDao::class.java)
        apiService = mock(PropertyApiService::class.java)
        userPrefs = mock(UserPreferencesRepository::class.java)
        context = mock(Context::class.java)
        workManager = mock(WorkManager::class.java)
        
        // Mock user preferences flow to return a default object
        `when`(userPrefs.userPreferencesFlow).thenReturn(flowOf(UserPreferences()))
        
        // Initialize repository with all required dependencies
        repository = PropertyRepository(
            propertyDao = propertyDao,
            propertyApiService = apiService,
            userPreferencesRepository = userPrefs,
            context = context,
            workManager = workManager
        )
    }

    @Test
    fun allProperties_returnsFromDao() = runTest {
        val properties = listOf(
            Property(id = 1, name = "Test 1", address = "Addr 1", price = 100.0, description = "Desc 1"),
            Property(id = 2, name = "Test 2", address = "Addr 2", price = 200.0, description = "Desc 2")
        )
        `when`(propertyDao.getAllProperties()).thenReturn(flowOf(properties))

        val result = repository.allProperties.first()
        assertEquals(properties, result)
    }

    @Test
    fun insert_callsDaoWithUnsyncedStatus() = runTest {
        val property = Property(name = "New", address = "Addr", price = 50.0, description = "Desc")
        // The repository sets isSynced = false before local insertion
        val expectedLocalProperty = property.copy(isSynced = false)
        
        repository.insert(property)
        
        verify(propertyDao).insertProperty(expectedLocalProperty)
    }
}
