package com.example.translatorappproject.domain.repository

import android.graphics.Bitmap
import com.example.translatorappproject.domain.model.RecognizedTextBlock

interface TextRecognizerRepository {
    suspend fun recognize(bitmap: Bitmap, languageHint: String? = null): List<RecognizedTextBlock>
}
