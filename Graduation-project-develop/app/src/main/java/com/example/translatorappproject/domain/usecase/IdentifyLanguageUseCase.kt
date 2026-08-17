package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.LanguageIdentifierRepository

class IdentifyLanguageUseCase(
    private val languageIdentifierRepository: LanguageIdentifierRepository
) {
    suspend operator fun invoke(text: String): String =
        languageIdentifierRepository.identify(text)
}
