package com.example.translatorappproject.di

import com.example.translatorappproject.domain.usecase.AddHistoryUseCase
import com.example.translatorappproject.domain.usecase.DeleteAllHistoryUseCase
import com.example.translatorappproject.domain.usecase.DeleteHistoryUseCase
import com.example.translatorappproject.domain.usecase.GetAllHistoryUseCase
import com.example.translatorappproject.domain.usecase.GetFavoritesUseCase
import com.example.translatorappproject.domain.usecase.GetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.GetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.IdentifyLanguageUseCase
import com.example.translatorappproject.domain.usecase.RecognizeTextUseCase
import com.example.translatorappproject.domain.usecase.SetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SwapLanguagesUseCase
import com.example.translatorappproject.domain.usecase.ToggleFavoriteUseCase
import com.example.translatorappproject.domain.usecase.TranslateImageUseCase
import com.example.translatorappproject.domain.usecase.TranslateTextUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { TranslateTextUseCase(get()) }
    factory { AddHistoryUseCase(get()) }
    factory { DeleteHistoryUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { GetAllHistoryUseCase(get()) }
    factory { GetFavoritesUseCase(get()) }
    factory { DeleteAllHistoryUseCase(get()) }
    factory { GetSourceLanguageUseCase(get()) }
    factory { GetTargetLanguageUseCase(get()) }
    factory { SetSourceLanguageUseCase(get()) }
    factory { SetTargetLanguageUseCase(get()) }
    factory { SwapLanguagesUseCase(get()) }
    factory { IdentifyLanguageUseCase(get()) }
    factory { RecognizeTextUseCase(get()) }
    factory { TranslateImageUseCase(get()) }
}
