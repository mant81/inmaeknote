package com.sschoi.inmaeknote.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_cards")
data class BusinessCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val company: String? = null,
    val position: String? = null,
    val phoneNumber: String? = null,
    val email: String? = null,
    val address: String? = null,
    val memo: String? = null,
    val imagePath: String? = null,
    val tags: String? = null, // Comma separated tags
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
