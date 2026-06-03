package com.example.varsitylegae.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): User?

    @Query("UPDATE users SET profilePictureUrl = :url WHERE userId = :userId")
    suspend fun updateProfilePicture(userId: String, url: String)

    @Query("UPDATE users SET rating = :rating, reviewCount = :count WHERE userId = :userId")
    suspend fun updateUserRating(userId: String, rating: Float, count: Int)
}
