package com.example.translatorappproject.domain.model

import android.graphics.Bitmap

data class TranslateImageResult(
    val annotatedBitmap: Bitmap,
    val recognizedText: String,
    val translatedText: String
)
