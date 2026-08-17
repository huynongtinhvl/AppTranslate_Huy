package com.example.translatorappproject.domain.model

import android.graphics.Rect

data class RecognizedTextBlock(
    val text: String,
    val boundingBox: Rect
)
