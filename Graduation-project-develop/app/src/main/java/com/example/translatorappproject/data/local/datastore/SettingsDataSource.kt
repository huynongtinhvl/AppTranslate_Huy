package com.example.translatorappproject.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

interface SettingsDataSource {
    val sourceLanguage: Flow<String>
    val targetLanguage: Flow<String>
    suspend fun setSourceLanguage(code: String)
    suspend fun setTargetLanguage(code: String)
    suspend fun swap()
}

class SettingsDataSourceImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsDataSource {

    override val sourceLanguage: Flow<String> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SOURCE_LANGUAGE] ?: "Vietnamese"
    }

    override val targetLanguage: Flow<String> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.TARGET_LANGUAGE] ?: "English"
    }

    override suspend fun setSourceLanguage(code: String) {
        dataStore.edit { it[PreferencesKeys.SOURCE_LANGUAGE] = code }
    }

    override suspend fun setTargetLanguage(code: String) {
        dataStore.edit { it[PreferencesKeys.TARGET_LANGUAGE] = code }
    }

    override suspend fun swap() {
        val src = sourceLanguage.first()
        val tgt = targetLanguage.first()
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.SOURCE_LANGUAGE] = tgt
            prefs[PreferencesKeys.TARGET_LANGUAGE] = src
        }
    }
}
