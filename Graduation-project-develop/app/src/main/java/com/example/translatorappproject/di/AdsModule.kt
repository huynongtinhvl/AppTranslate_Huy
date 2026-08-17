package com.example.translatorappproject.di

import com.example.translatorappproject.data.local.datastore.AdsPreferenceDataSource
import org.koin.dsl.module

val adsModule = module {
    single { AdsPreferenceDataSource(get()) }
}
