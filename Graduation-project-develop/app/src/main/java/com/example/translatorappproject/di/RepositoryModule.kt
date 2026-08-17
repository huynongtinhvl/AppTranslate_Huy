package com.example.translatorappproject.di

import com.example.translatorappproject.data.repository.GoogleTextTranslateRepositoryImpl
import com.example.translatorappproject.data.repository.HistoryRepositoryImpl
import com.example.translatorappproject.data.repository.LanguageIdentifierRepositoryImpl
import com.example.translatorappproject.data.repository.RemoteConfigRepositoryImpl
import com.example.translatorappproject.data.repository.SettingsRepositoryImpl
import com.example.translatorappproject.data.repository.TextRecognizerRepositoryImpl
import com.example.translatorappproject.data.repository.TranslateImageRepositoryImpl
import com.example.translatorappproject.domain.repository.HistoryRepository
import com.example.translatorappproject.domain.repository.LanguageIdentifierRepository
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.example.translatorappproject.domain.repository.SettingsRepository
import com.example.translatorappproject.domain.repository.TextRecognizerRepository
import com.example.translatorappproject.domain.repository.TextTranslateRepository
import com.example.translatorappproject.domain.repository.TranslateImageRepository
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val repositoryModule = module {
    single<RemoteConfigRepository> {
        RemoteConfigRepositoryImpl(
            firebaseRemoteConfig = FirebaseRemoteConfig.getInstance(),
            scope = get<CoroutineScope>(named("worker_scope")),
        )
    }

    single<TextTranslateRepository> { GoogleTextTranslateRepositoryImpl(get(), get()) }
    single<HistoryRepository> { HistoryRepositoryImpl(get()) }
    single<LanguageIdentifierRepository> { LanguageIdentifierRepositoryImpl(get()) }
    single<TextRecognizerRepository> { TextRecognizerRepositoryImpl(get()) }
    single<TranslateImageRepository> {
        TranslateImageRepositoryImpl(androidContext(), get(), get())
    }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
}
