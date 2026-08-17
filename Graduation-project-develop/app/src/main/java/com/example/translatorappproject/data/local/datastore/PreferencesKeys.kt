package com.example.translatorappproject.data.local.datastore

import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    val SOURCE_LANGUAGE = stringPreferencesKey("source_language")
    val TARGET_LANGUAGE = stringPreferencesKey("target_language")
}
