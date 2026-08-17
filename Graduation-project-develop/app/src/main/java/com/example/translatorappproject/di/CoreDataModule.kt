package com.example.translatorappproject.di

import com.example.translatorappproject.observer.NetworkObserver
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val coreDataModule = module {
    single<CoroutineScope>(named("worker_scope")) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO + CoroutineName("worker_scope"))
    }
    single { NetworkObserver(androidContext()) }
}
