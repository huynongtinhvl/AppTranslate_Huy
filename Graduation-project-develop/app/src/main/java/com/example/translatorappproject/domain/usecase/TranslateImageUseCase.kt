package com.example.translatorappproject.domain.usecase

import android.graphics.Bitmap
import com.example.translatorappproject.domain.model.TranslateImageResult
import com.example.translatorappproject.domain.repository.TranslateImageRepository

class TranslateImageUseCase(
    private val translateImageRepository: TranslateImageRepository
) {
    suspend operator fun invoke(bitmap: Bitmap, targetLanguage: String): TranslateImageResult =
        translateImageRepository.translateImage(bitmap, targetLanguage)
}
