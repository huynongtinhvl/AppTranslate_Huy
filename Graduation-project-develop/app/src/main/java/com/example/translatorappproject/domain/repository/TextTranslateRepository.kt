package com.example.translatorappproject.domain.repository

interface TextTranslateRepository {
    suspend fun translate(text: String, srcCode: String, targetCode: String): String
}
