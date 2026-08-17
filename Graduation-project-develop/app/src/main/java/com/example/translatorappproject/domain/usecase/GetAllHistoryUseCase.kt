package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow

class GetAllHistoryUseCase(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(): Flow<List<HistoryItem>> =
        historyRepository.getAllHistory()
}
