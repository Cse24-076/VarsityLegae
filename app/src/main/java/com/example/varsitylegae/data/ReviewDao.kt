package com.example.varsitylegae.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)

    @Query("SELECT * FROM reviews WHERE revieweeId = :userId ORDER BY timestamp DESC")
    fun getReviewsForUser(userId: String): Flow<List<Review>>

    @Query("SELECT AVG(rating) FROM reviews WHERE revieweeId = :userId")
    suspend fun getAverageRating(userId: String): Float?
}
