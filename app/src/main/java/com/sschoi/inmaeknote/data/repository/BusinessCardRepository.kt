package com.sschoi.inmaeknote.data.repository

import com.sschoi.inmaeknote.data.local.BusinessCardDao
import com.sschoi.inmaeknote.data.local.EventRecordDao
import com.sschoi.inmaeknote.data.model.BusinessCard
import com.sschoi.inmaeknote.data.model.EventRecord
import com.sschoi.inmaeknote.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class BusinessCardRepository(
    private val cardDao: BusinessCardDao,
    private val eventDao: EventRecordDao,
    private val apiService: ApiService
) {
    // Card Operations
    val allCards: Flow<List<BusinessCard>> = cardDao.getAllCards()
    fun searchCards(query: String): Flow<List<BusinessCard>> = cardDao.searchCards(query)
    suspend fun insertCard(card: BusinessCard): Long = cardDao.insertCard(card)
    suspend fun updateCard(card: BusinessCard) = cardDao.updateCard(card)
    suspend fun deleteCard(card: BusinessCard) = cardDao.deleteCard(card)
    suspend fun getCardById(id: Long): BusinessCard? = cardDao.getCardById(id)

    // Event Operations
    val allEvents: Flow<List<EventRecord>> = eventDao.getAllEvents()
    suspend fun insertEvent(event: EventRecord): Long = eventDao.insertEvent(event)
    suspend fun updateEvent(event: EventRecord) = eventDao.updateEvent(event)
    suspend fun deleteEvent(event: EventRecord) = eventDao.deleteEvent(event)
    suspend fun getEventById(id: Long): EventRecord? = eventDao.getEventById(id)

    suspend fun syncUnsyncedCards() {
        val unsyncedCards = cardDao.getUnsyncedCards()
        unsyncedCards.forEach { card ->
            try {
                val response = apiService.syncCard(card)
                if (response.isSuccessful) {
                    cardDao.updateCard(card.copy(isSynced = true))
                }
            } catch (e: Exception) {
                // Handle network error or logging
            }
        }
    }
}
