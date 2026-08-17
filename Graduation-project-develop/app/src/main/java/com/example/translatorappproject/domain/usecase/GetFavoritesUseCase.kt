package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritesUseCase(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(): Flow<List<HistoryItem>> =
        historyRepository.getFavorites()
}
