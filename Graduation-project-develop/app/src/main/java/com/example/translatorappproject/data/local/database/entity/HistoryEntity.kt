package com.example.translatorappproject.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inputText: String,
    val outputText: String,
    val srcLanguage: String,
    val targetLanguage: String,
    val timestamp: Long,
    val isFavorite: Boolean
)
