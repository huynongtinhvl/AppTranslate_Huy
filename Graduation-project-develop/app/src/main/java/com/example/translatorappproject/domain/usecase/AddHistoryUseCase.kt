package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.repository.HistoryRepository

class AddHistoryUseCase(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(item: HistoryItem): Long =
        historyRepository.addHistory(item)
}
