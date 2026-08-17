package com.example.translatorappproject.domain.model

data class TranslateResult(
    val originalText: String,
    val translatedText: String,
    val srcLang: String,
    val targetLang: String
)
