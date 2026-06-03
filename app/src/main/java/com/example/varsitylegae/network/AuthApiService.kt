package com.example.varsitylegae.network

import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val surname: String,
    val school: String,
    val email: String,
    val password: String,
    val role: String = "Student"
)

data class AuthResponse(
    val token: String,
    @Json(name = "user_id") val userId: String,
    val name: String,
    val surname: String? = null,
    val school: String? = null,
    val email: String,
    val role: String = "Student",
    @Json(name = "profile_picture_url") val profilePictureUrl: String? = null
)

interface AuthApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse
}
