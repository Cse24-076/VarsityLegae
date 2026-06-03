package com.example.varsitylegae.ui.screens

import com.example.varsitylegae.data.Property
import com.example.varsitylegae.data.PropertyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var repository: PropertyRepository
    private lateinit var viewModel: HomeViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(PropertyRepository::class.java)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun properties_emitsFromRepository() = runTest {
        val properties = listOf(Property(id = 1, name = "Test", address = "Addr", price = 100.0, description = "Desc"))
        `when`(repository.allProperties).thenReturn(flowOf(properties))
        viewModel = HomeViewModel(repository)

        // Give some time for StateFlow to collect
        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.properties.value
        assertEquals(properties, result)
    }
}
