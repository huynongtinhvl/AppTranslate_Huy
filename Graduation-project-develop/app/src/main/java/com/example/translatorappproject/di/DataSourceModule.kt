package com.example.translatorappproject.di

import android.content.ContentResolver
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import com.example.translatorappproject.data.local.database.AppDatabase
import com.example.translatorappproject.data.local.datastore.SettingsDataSource
import com.example.translatorappproject.data.local.datastore.SettingsDataSourceImpl
import com.example.translatorappproject.data.local.datastore.settingsDataStore
import com.example.translatorappproject.data.local.mlkit.MlKitLanguageIdDataSource
import com.example.translatorappproject.data.local.mlkit.MlKitTextRecognizerDataSource
import com.example.translatorappproject.data.local.speech.AndroidSpeechRecognizerHelper
import com.example.translatorappproject.data.local.speech.AndroidTextToSpeechHelper
import com.example.translatorappproject.data.util.LanguageCodeMapper
import com.example.translatorappproject.domain.port.SpeechRecognizerPort
import com.example.translatorappproject.domain.port.TextToSpeechPort
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataSourceModule = module {
    single<ContentResolver> { androidContext().contentResolver }

    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.DB_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    single { get<AppDatabase>().historyDao() }
    single { get<AppDatabase>().checklistDao() }

    single<DataStore<Preferences>> { androidContext().settingsDataStore }
    single<SettingsDataSource> { SettingsDataSourceImpl(get()) }
    single { MlKitLanguageIdDataSource() }
    single { MlKitTextRecognizerDataSource() }
    single { LanguageCodeMapper() }
    single<SpeechRecognizerPort> { AndroidSpeechRecognizerHelper(androidContext()) }
    single<TextToSpeechPort> { AndroidTextToSpeechHelper(androidContext()) }
}
