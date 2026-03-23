package com.sschoi.inmaeknote.data.local

import androidx.room.*
import com.sschoi.inmaeknote.data.model.BusinessCard
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessCardDao {
    @Query("SELECT * FROM business_cards ORDER BY createdAt DESC")
    fun getAllCards(): Flow<List<BusinessCard>>

    @Query("SELECT * FROM business_cards WHERE id = :id")
    suspend fun getCardById(id: Long): BusinessCard?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: BusinessCard): Long

    @Update
    suspend fun updateCard(card: BusinessCard)

    @Delete
    suspend fun deleteCard(card: BusinessCard)

    @Query("SELECT * FROM business_cards WHERE name LIKE '%' || :query || '%' OR company LIKE '%' || :query || '%'")
    fun searchCards(query: String): Flow<List<BusinessCard>>

    @Query("SELECT * FROM business_cards WHERE isSynced = 0")
    suspend fun getUnsyncedCards(): List<BusinessCard>
}
