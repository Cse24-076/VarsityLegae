package com.example.varsitylegae.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE isSaved = 1")
    fun getSavedProperties(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE ownerId = :ownerId")
    fun getPropertiesByOwner(ownerId: String): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE id = :id")
    fun getPropertyStream(id: Int): Flow<Property?>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: Int): Property?

    @Query("SELECT * FROM properties WHERE isSynced = 0")
    suspend fun getUnsyncedProperties(): List<Property>

    @Query("SELECT COUNT(*) FROM properties WHERE isSynced = 0")
    fun getUnsyncedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: Property)

    @Update
    suspend fun updateProperty(property: Property)

    @Delete
    suspend fun deleteProperty(property: Property)

    @Query("DELETE FROM properties")
    suspend fun deleteAllProperties()
}
