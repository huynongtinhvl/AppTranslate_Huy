package com.example.translatorappproject.domain.usecase

import android.graphics.Bitmap
import com.example.translatorappproject.domain.model.RecognizedTextBlock
import com.example.translatorappproject.domain.repository.TextRecognizerRepository

class RecognizeTextUseCase(
    private val textRecognizerRepository: TextRecognizerRepository
) {
    suspend operator fun invoke(bitmap: Bitmap, languageHint: String? = null): List<RecognizedTextBlock> =
        textRecognizerRepository.recognize(bitmap, languageHint)
}
