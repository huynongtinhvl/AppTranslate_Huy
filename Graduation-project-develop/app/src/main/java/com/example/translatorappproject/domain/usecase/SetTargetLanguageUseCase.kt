package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.SettingsRepository

class SetTargetLanguageUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(code: String) =
        settingsRepository.setTargetLanguage(code)
}
