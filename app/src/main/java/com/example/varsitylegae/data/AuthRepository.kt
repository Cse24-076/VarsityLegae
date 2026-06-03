package com.example.varsitylegae.data

import com.example.varsitylegae.network.AuthApiService
import com.example.varsitylegae.network.AuthResponse
import com.example.varsitylegae.network.LoginRequest
import com.example.varsitylegae.network.RegisterRequest
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(
    private val authApiService: AuthApiService,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userDao: UserDao
) {
    suspend fun login(email: String, password: String) {
        try {
            val response = authApiService.login(LoginRequest(email, password))
            saveSession(response)
            // Cache user locally
            userDao.insert(User(
                email = response.email,
                name = response.name,
                surname = response.surname ?: "",
                school = response.school ?: "",
                password = password,
                role = response.role,
                userId = response.userId,
                profilePictureUrl = response.profilePictureUrl
            ))
        } catch (e: Exception) {
            // Fallback to local database
            val localUser = userDao.login(email, password)
            if (localUser != null) {
                userPreferencesRepository.saveAuthData("local_token", localUser.userId)
                userPreferencesRepository.updateName(localUser.name)
                userPreferencesRepository.updateSurname(localUser.surname)
                userPreferencesRepository.updateSchool(localUser.school)
                userPreferencesRepository.updateEmail(localUser.email)
                userPreferencesRepository.updateRole(localUser.role)
                userPreferencesRepository.updateProfilePictureUrl(localUser.profilePictureUrl)
            } else {
                throw e
            }
        }
    }

    suspend fun register(name: String, surname: String, school: String, email: String, password: String, role: String) {
        // Always cache user locally first to ensure login works offline
        val localUser = User(email, name, surname, school, password, role)
        userDao.insert(localUser)
        
        try {
            val response = authApiService.register(RegisterRequest(name, surname, school, email, password, role))
            saveSession(response)
        } catch (e: Exception) {
            // Local fallback
            userPreferencesRepository.saveAuthData("local_token", localUser.userId)
            userPreferencesRepository.updateName(name)
            userPreferencesRepository.updateSurname(surname)
            userPreferencesRepository.updateSchool(school)
            userPreferencesRepository.updateEmail(email)
            userPreferencesRepository.updateRole(role)
        }
    }

    private suspend fun saveSession(response: AuthResponse) {
        userPreferencesRepository.saveAuthData(response.token, response.userId)
        userPreferencesRepository.updateName(response.name)
        userPreferencesRepository.updateSurname(response.surname)
        userPreferencesRepository.updateSchool(response.school)
        userPreferencesRepository.updateEmail(response.email)
        userPreferencesRepository.updateRole(response.role)
        userPreferencesRepository.updateProfilePictureUrl(response.profilePictureUrl)
    }

    suspend fun logout() {
        userPreferencesRepository.clearAuthData()
    }
}
