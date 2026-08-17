package com.example.translatorappproject.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AdsPreferenceDataSource(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_ADS_BLOCKED_UNTIL = longPreferencesKey("ads_blocked_until_ms")
        private val KEY_IS_FIRST_OPEN = booleanPreferencesKey("is_first_open")
    }

    val adsBlockedUntil: Flow<Long> = dataStore.data.map { prefs ->
        prefs[KEY_ADS_BLOCKED_UNTIL] ?: 0L
    }

    suspend fun isAdsBlocked(): Boolean =
        System.currentTimeMillis() < adsBlockedUntil.first()

    suspend fun blockAdsFor(days: Int) {
        val blockedUntil = System.currentTimeMillis() + days * 24L * 60 * 60 * 1000
        dataStore.edit { it[KEY_ADS_BLOCKED_UNTIL] = blockedUntil }
    }

    suspend fun clearBlock() {
        dataStore.edit { it[KEY_ADS_BLOCKED_UNTIL] = 0L }
    }

    suspend fun isFirstOpen(): Boolean =
        dataStore.data.first()[KEY_IS_FIRST_OPEN] ?: true

    suspend fun setFirstOpenDone() {
        dataStore.edit { it[KEY_IS_FIRST_OPEN] = false }
    }
}
