package com.sschoi.inmaeknote.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_records")
data class EventRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relation: String? = null,
    val eventType: String, // 결혼, 출산, 부고 등
    val date: Long,
    val location: String? = null,
    val amount: Long = 0,
    val memo: String? = null,
    val imagePath: String? = null,
    val reminderTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
