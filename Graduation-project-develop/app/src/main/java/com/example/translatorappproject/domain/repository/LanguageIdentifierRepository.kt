package com.example.translatorappproject.domain.repository

interface LanguageIdentifierRepository {
    suspend fun identify(text: String): String
}
