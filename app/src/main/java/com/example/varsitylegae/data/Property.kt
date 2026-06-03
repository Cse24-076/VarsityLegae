package com.example.varsitylegae.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class Property(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val address: String,
    val price: Double,
    val description: String,
    val imageUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isSaved: Boolean = false,
    val ownerId: String? = null,
    val ownerPhone: String? = null,
    val ownerEmail: String? = null,
    val isSynced: Boolean = true,
    val propertyType: String = "Other",
    val imageUrls: List<String> = emptyList(),
    val availableDate: Long? = null,
    val depositAmount: Double? = null,
    val status: String = "Available", // "Available" or "Reserved"
    val hasWifi: Boolean = false,
    val hasBed: Boolean = false,
    val hasBath: Boolean = false,
    val hasParking: Boolean = false
)
