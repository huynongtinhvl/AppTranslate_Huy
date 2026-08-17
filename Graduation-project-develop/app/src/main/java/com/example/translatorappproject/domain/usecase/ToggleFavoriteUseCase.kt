package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.HistoryRepository

class ToggleFavoriteUseCase(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(id: Long) =
        historyRepository.toggleFavorite(id)
}
