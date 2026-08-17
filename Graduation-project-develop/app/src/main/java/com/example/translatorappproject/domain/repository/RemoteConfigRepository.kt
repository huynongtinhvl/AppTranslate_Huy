package com.example.translatorappproject.domain.repository

import com.example.translatorappproject.utils.config.DataKey
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.flow.Flow

interface RemoteConfigRepository {
    fun <T> getRemoteConfigValueFlow(key: DataKey<T>): Flow<T>
    fun syncRemoteConfigs(remoteConfig: FirebaseRemoteConfig)
}
