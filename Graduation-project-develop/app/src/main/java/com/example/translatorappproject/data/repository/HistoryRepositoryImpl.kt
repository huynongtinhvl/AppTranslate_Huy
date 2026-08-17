package com.example.translatorappproject.data.repository

import com.example.translatorappproject.data.local.database.dao.HistoryDao
import com.example.translatorappproject.data.mapper.toDomain
import com.example.translatorappproject.data.mapper.toEntity
import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepositoryImpl(
    private val dao: HistoryDao
) : HistoryRepository {

    override fun getAllHistory(): Flow<List<HistoryItem>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getFavorites(): Flow<List<HistoryItem>> =
        dao.getFavorites().map { list -> list.map { it.toDomain() } }

    override suspend fun addHistory(item: HistoryItem): Long =
        dao.insert(item.toEntity())

    override suspend fun deleteHistory(id: Long) = dao.delete(id)

    override suspend fun toggleFavorite(id: Long) = dao.toggleFavorite(id)

    override suspend fun deleteAll() = dao.deleteAll()
}
