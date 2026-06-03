package com.example.varsitylegae.data

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

data class UserPreferences(
    val name: String = "Guest User",
    val surname: String? = null,
    val school: String? = null,
    val email: String = "guest@example.com",
    val authToken: String? = null,
    val userId: String? = null,
    val role: String = "Student",
    val profilePictureUrl: String? = null,
    val alertMinPrice: Float = 0f,
    val alertMaxPrice: Float = 10000f,
    val alertPropertyType: String? = null
)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object PreferencesKeys {
        val NAME = stringPreferencesKey("user_name")
        val SURNAME = stringPreferencesKey("user_surname")
        val SCHOOL = stringPreferencesKey("user_school")
        val EMAIL = stringPreferencesKey("user_email")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = stringPreferencesKey("user_id")
        val ROLE = stringPreferencesKey("user_role")
        val PROFILE_PICTURE_URL = stringPreferencesKey("profile_picture_url")
        val ALERT_MIN_PRICE = floatPreferencesKey("alert_min_price")
        val ALERT_MAX_PRICE = floatPreferencesKey("alert_max_price")
        val ALERT_PROPERTY_TYPE = stringPreferencesKey("alert_property_type")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.e(TAG, "Error reading preferences.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val name = preferences[PreferencesKeys.NAME] ?: "Guest User"
            val surname = preferences[PreferencesKeys.SURNAME]
            val school = preferences[PreferencesKeys.SCHOOL]
            val email = preferences[PreferencesKeys.EMAIL] ?: "guest@example.com"
            val authToken = preferences[PreferencesKeys.AUTH_TOKEN]
            val userId = preferences[PreferencesKeys.USER_ID]
            val role = preferences[PreferencesKeys.ROLE] ?: "Student"
            val profilePictureUrl = preferences[PreferencesKeys.PROFILE_PICTURE_URL]
            val minPrice = preferences[PreferencesKeys.ALERT_MIN_PRICE] ?: 0f
            val maxPrice = preferences[PreferencesKeys.ALERT_MAX_PRICE] ?: 10000f
            val type = preferences[PreferencesKeys.ALERT_PROPERTY_TYPE]
            UserPreferences(name, surname, school, email, authToken, userId, role, profilePictureUrl, minPrice, maxPrice, type)
        }

    suspend fun updateRole(role: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ROLE] = role
        }
    }

    suspend fun updateName(name: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.NAME] = name
        }
    }

    suspend fun updateSurname(surname: String?) {
        dataStore.edit { preferences ->
            if (surname != null) {
                preferences[PreferencesKeys.SURNAME] = surname
            } else {
                preferences.remove(PreferencesKeys.SURNAME)
            }
        }
    }

    suspend fun updateSchool(school: String?) {
        dataStore.edit { preferences ->
            if (school != null) {
                preferences[PreferencesKeys.SCHOOL] = school
            } else {
                preferences.remove(PreferencesKeys.SCHOOL)
            }
        }
    }

    suspend fun updateProfilePictureUrl(url: String?) {
        dataStore.edit { preferences ->
            if (url != null) {
                preferences[PreferencesKeys.PROFILE_PICTURE_URL] = url
            } else {
                preferences.remove(PreferencesKeys.PROFILE_PICTURE_URL)
            }
        }
    }

    suspend fun updateEmail(email: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.EMAIL] = email
        }
    }

    suspend fun saveAuthData(token: String, userId: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTH_TOKEN] = token
            preferences[PreferencesKeys.USER_ID] = userId
        }
    }

    suspend fun clearAuthData() {
        dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.AUTH_TOKEN)
            preferences.remove(PreferencesKeys.USER_ID)
        }
    }

    suspend fun updateAlertPreferences(minPrice: Float, maxPrice: Float, type: String?) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ALERT_MIN_PRICE] = minPrice
            preferences[PreferencesKeys.ALERT_MAX_PRICE] = maxPrice
            if (type != null) {
                preferences[PreferencesKeys.ALERT_PROPERTY_TYPE] = type
            } else {
                preferences.remove(PreferencesKeys.ALERT_PROPERTY_TYPE)
            }
        }
    }

    companion object {
        private const val TAG = "UserPreferencesRepo"
    }
}
