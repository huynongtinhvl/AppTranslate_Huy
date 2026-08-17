package com.example.translatorappproject.di

import com.example.translatorappproject.presentation.activity.main.MainViewModel
import com.example.translatorappproject.presentation.activity.onboarding.OnboardingViewModel
import com.example.translatorappproject.presentation.activity.splash.SplashViewModel
import com.example.translatorappproject.presentation.feature.cameratranslator.CameraTranslatorViewModel
import com.example.translatorappproject.presentation.feature.cameratranslator.preview.PreviewViewModel
import com.example.translatorappproject.presentation.feature.conversation.ConversationViewModel
import com.example.translatorappproject.presentation.feature.favorite.FavoriteViewModel
import com.example.translatorappproject.presentation.feature.history.HistoryViewModel
import com.example.translatorappproject.presentation.feature.home.HomeViewModel
import com.example.translatorappproject.presentation.feature.texttranslator.TextTranslatorViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::SplashViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::TextTranslatorViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::FavoriteViewModel)
    viewModelOf(::ConversationViewModel)

    viewModelOf(::CameraTranslatorViewModel)
    viewModel {
        PreviewViewModel(
            context = androidContext(),
            translateImageUseCase = get(),
            getSourceLanguageUseCase = get(),
            getTargetLanguageUseCase = get(),
            setSourceLanguageUseCase = get(),
            setTargetLanguageUseCase = get(),
            swapLanguagesUseCase = get(),
            addHistoryUseCase = get(),
            toggleFavoriteUseCase = get()
        )
    }
}
