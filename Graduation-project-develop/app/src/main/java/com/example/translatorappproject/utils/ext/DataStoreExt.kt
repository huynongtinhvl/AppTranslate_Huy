package com.example.translatorappproject.utils.ext

import android.content.Context
import androidx.annotation.RawRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map



suspend fun <T> DataStore<Preferences>.saveValue(key: String, value: T) {
    val prefKey = when (value) {
        is String -> stringPreferencesKey(key)
        is Boolean -> booleanPreferencesKey(key)
        is Int -> intPreferencesKey(key)
        is Long -> longPreferencesKey(key)
        else -> throw IllegalArgumentException("Unsupported type")
    }

    this.edit { prefs ->
        when (value) {
            is String -> prefs[prefKey as Preferences.Key<String>] = value
            is Boolean -> prefs[prefKey as Preferences.Key<Boolean>] = value
            is Int -> prefs[prefKey as Preferences.Key<Int>] = value
            is Long -> prefs[prefKey as Preferences.Key<Long>] = value
        }
    }
}

fun <T> DataStore<Preferences>.getValueFlow(key: String, default: T): Flow<T> {
    val prefKey = when (default) {
        is String -> stringPreferencesKey(key)
        is Boolean -> booleanPreferencesKey(key)
        is Int -> intPreferencesKey(key)
        is Long -> longPreferencesKey(key)
        else -> throw IllegalArgumentException("Unsupported type")
    }

    return this.data.map { prefs ->
        when (default) {
            is String -> prefs[prefKey as Preferences.Key<String>] ?: default
            is Boolean -> prefs[prefKey as Preferences.Key<Boolean>] ?: default
            is Int -> prefs[prefKey as Preferences.Key<Int>] ?: default
            is Long -> prefs[prefKey as Preferences.Key<Long>] ?: default
            else -> default
        } as T
    }
}

fun loadJsonFromRaw(context: Context, @RawRes resId: Int): String {
    return try {
        context.resources.openRawResource(resId)
            .bufferedReader()
            .use { it.readText() }
    } catch (e: Exception) {
        ""
    }
}