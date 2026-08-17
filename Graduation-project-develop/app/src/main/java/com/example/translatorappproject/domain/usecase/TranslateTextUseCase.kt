package com.example.translatorappproject.domain.usecase

import com.example.translatorappproject.domain.repository.TextTranslateRepository

class TranslateTextUseCase(
    private val textTranslateRepository: TextTranslateRepository
) {
    suspend operator fun invoke(text: String, srcCode: String, targetCode: String): String =
        textTranslateRepository.translate(text, srcCode, targetCode)
}
