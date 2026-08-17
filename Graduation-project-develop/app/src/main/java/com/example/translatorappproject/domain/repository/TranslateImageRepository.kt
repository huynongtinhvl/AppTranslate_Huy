package com.example.translatorappproject.domain.repository

import android.graphics.Bitmap
import com.example.translatorappproject.domain.model.TranslateImageResult

interface TranslateImageRepository {
    suspend fun translateImage(bitmap: Bitmap, targetLanguage: String): TranslateImageResult
}
