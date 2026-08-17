package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class GetSourceLanguageUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<String> =
        settingsRepository.sourceLanguage
}
