package com.sschoi.inmaeknote.data.local

import androidx.room.*
import com.sschoi.inmaeknote.data.model.EventRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface EventRecordDao {
    @Query("SELECT * FROM event_records ORDER BY date ASC")
    fun getAllEvents(): Flow<List<EventRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventRecord): Long

    @Update
    suspend fun updateEvent(event: EventRecord)

    @Delete
    suspend fun deleteEvent(event: EventRecord)

    @Query("SELECT * FROM event_records WHERE id = :id")
    suspend fun getEventById(id: Long): EventRecord?
}
