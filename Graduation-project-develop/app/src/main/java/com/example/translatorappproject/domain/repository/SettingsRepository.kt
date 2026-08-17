package com.example.translatorappproject.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val sourceLanguage: Flow<String>
    val targetLanguage: Flow<String>
    suspend fun setSourceLanguage(code: String)
    suspend fun setTargetLanguage(code: String)
    suspend fun swap()
}
