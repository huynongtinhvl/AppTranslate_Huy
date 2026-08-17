package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.SettingsRepository

class SetSourceLanguageUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(code: String) =
        settingsRepository.setSourceLanguage(code)
}
