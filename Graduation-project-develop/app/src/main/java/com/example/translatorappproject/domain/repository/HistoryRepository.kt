package com.example.translatorappproject.domain.repository

import com.example.translatorappproject.domain.model.HistoryItem
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getAllHistory(): Flow<List<HistoryItem>>
    fun getFavorites(): Flow<List<HistoryItem>>
    suspend fun addHistory(item: HistoryItem): Long
    suspend fun deleteHistory(id: Long)
    suspend fun toggleFavorite(id: Long)
    suspend fun deleteAll()
}
