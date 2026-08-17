package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.HistoryRepository

class DeleteHistoryUseCase(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(id: Long) =
        historyRepository.deleteHistory(id)
}
