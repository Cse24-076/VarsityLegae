package com.example.varsitylegae.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val email: String,
    val name: String,
    val surname: String,
    val school: String = "",
    val password: String,
    val role: String = "Student", // "Student" or "Landlord"
    val userId: String = java.util.UUID.randomUUID().toString(),
    val profilePictureUrl: String? = null,
    val rating: Float = 0f,
    val reviewCount: Int = 0
)
