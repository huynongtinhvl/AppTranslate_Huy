package com.example.translatorappproject.data.repository

import android.graphics.Bitmap
import com.example.translatorappproject.data.local.mlkit.MlKitTextRecognizerDataSource
import com.example.translatorappproject.domain.model.RecognizedTextBlock
import com.example.translatorappproject.domain.repository.TextRecognizerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TextRecognizerRepositoryImpl(
    private val mlKitTextRecognizerDataSource: MlKitTextRecognizerDataSource
) : TextRecognizerRepository {

    override suspend fun recognize(
        bitmap: Bitmap,
        languageHint: String?
    ): List<RecognizedTextBlock> = withContext(Dispatchers.IO) {
        mlKitTextRecognizerDataSource.recognize(bitmap, languageHint)
    }
}
