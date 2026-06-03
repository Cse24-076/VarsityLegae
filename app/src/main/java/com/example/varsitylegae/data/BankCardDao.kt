package com.example.varsitylegae.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BankCardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: BankCard)

    @Query("SELECT * FROM bank_cards WHERE userId = :userId")
    fun getCardsForUser(userId: String): Flow<List<BankCard>>

    @Delete
    suspend fun deleteCard(card: BankCard)
}
