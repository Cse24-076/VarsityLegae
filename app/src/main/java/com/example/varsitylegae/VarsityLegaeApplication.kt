package com.example.varsitylegae

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.varsitylegae.data.AppDatabase
import com.example.varsitylegae.data.PropertyRepository
import com.example.varsitylegae.data.UserPreferencesRepository
import com.example.varsitylegae.network.NetworkModule

private const val USER_PREFERENCES_NAME = "user_preferences"
private val Context.dataStore by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

class VarsityLegaeApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: PropertyRepository by lazy { 
        PropertyRepository(
            database.propertyDao(),
            NetworkModule.propertyApiService,
            userPreferencesRepository,
            this
        ) 
    }
    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(dataStore)
    }
}
