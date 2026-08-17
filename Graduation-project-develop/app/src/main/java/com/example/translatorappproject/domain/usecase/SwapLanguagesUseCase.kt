package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.SettingsRepository

class SwapLanguagesUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke() =
        settingsRepository.swap()
}
