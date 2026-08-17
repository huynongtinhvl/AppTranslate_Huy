package com.example.translatorappproject.data.repository

import android.util.Log
import com.example.translatorappproject.BuildConfig
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.example.translatorappproject.utils.config.DataKey
import com.example.translatorappproject.utils.config.RemoteConfigKeys
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RemoteConfigRepositoryImpl(
    private val firebaseRemoteConfig: FirebaseRemoteConfig,
    private val scope: CoroutineScope,
) : RemoteConfigRepository {

    private companion object {
        const val TAG = "RemoteConfigRepo"
        const val DEV_MIN_FETCH_INTERVAL_SEC = 0L  // dev: fetch mỗi launch
        const val PROD_MIN_FETCH_INTERVAL_SEC = 3600L
    }

    private val defaultMap: Map<String, Any> =
        RemoteConfigKeys.all.associate { key ->
            when (key) {
                is DataKey.StringKey -> key.key to key.default
                is DataKey.BooleanKey -> key.key to key.default
                is DataKey.IntKey -> key.key to key.default
                is DataKey.LongKey -> key.key to key.default
            }
        }

    private val syncTrigger = MutableStateFlow(0)

    init {
        firebaseRemoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds =
                    if (BuildConfig.IS_DEV) DEV_MIN_FETCH_INTERVAL_SEC
                    else PROD_MIN_FETCH_INTERVAL_SEC
            }
        )
        firebaseRemoteConfig.setDefaultsAsync(defaultMap)
    }

    override fun syncRemoteConfigs(remoteConfig: FirebaseRemoteConfig) {
        scope.launch {
            try {
                remoteConfig.setDefaultsAsync(defaultMap).await()
                val activated = remoteConfig.fetchAndActivate().await()
                Log.d(TAG, "fetchAndActivate result=$activated")
                syncTrigger.value++
            } catch (e: Exception) {
                Log.e(TAG, "Failed to sync remote configs", e)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> getRemoteConfigValueFlow(key: DataKey<T>): Flow<T> {
        return syncTrigger.map {
            // STATIC = chưa có default nào, fallback về key.default
            val isStatic = firebaseRemoteConfig.getValue(key.key).source ==
                FirebaseRemoteConfig.VALUE_SOURCE_STATIC
            if (isStatic) {
                key.default as T
            } else {
                when (key) {
                    is DataKey.BooleanKey -> firebaseRemoteConfig.getBoolean(key.key) as T
                    is DataKey.StringKey -> firebaseRemoteConfig.getString(key.key) as T
                    is DataKey.IntKey -> firebaseRemoteConfig.getLong(key.key).toInt() as T
                    is DataKey.LongKey -> firebaseRemoteConfig.getLong(key.key) as T
                }
            }
        }
    }
}
