package com.example.translatorappproject.data.repository

import com.example.translatorappproject.data.local.datastore.SettingsDataSource
import com.example.translatorappproject.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val dataSource: SettingsDataSource
) : SettingsRepository {
    override val sourceLanguage: Flow<String> = dataSource.sourceLanguage
    override val targetLanguage: Flow<String> = dataSource.targetLanguage
    override suspend fun setSourceLanguage(code: String) = dataSource.setSourceLanguage(code)
    override suspend fun setTargetLanguage(code: String) = dataSource.setTargetLanguage(code)
    override suspend fun swap() = dataSource.swap()
}
