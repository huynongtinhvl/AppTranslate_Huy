package com.example.translatorappproject.presentation.feature.texttranslator

import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.model.LanguageItem
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object TextTranslatorContract {

    enum class LanguagePickerSide { SRC, TARGET }

    data class State(
        val srcLanguage: LanguageItem,
        val targetLanguage: LanguageItem,
        val inputText: String = "",
        val translatedText: String = "",
        val isTranslating: Boolean = false,
        val isListening: Boolean = false,
        val isPlayingSrc: Boolean = false,
        val isPlayingTarget: Boolean = false,
        val isFavorite: Boolean = false,
        val currentItem: HistoryItem? = null,
        val showLanguagePicker: LanguagePickerSide? = null
    ) : UiState

    sealed interface Event : UiEvent {
        data class OnInputChange(val text: String) : Event
        data object OnTranslate : Event
        data object OnSwap : Event
        data class OnChooseLanguage(val side: LanguagePickerSide) : Event
        data class OnLanguageSelected(val language: LanguageItem) : Event
        data object OnDismissLanguagePicker : Event
        data object OnMicClick : Event
        data object OnStopListening : Event
        data class OnVolumeClick(val side: LanguagePickerSide) : Event
        data object OnCopy : Event
        data object OnShare : Event
        data object OnToggleFavorite : Event
        data class OnPrefill(val item: HistoryItem) : Event
    }

    sealed interface Effect : UiEffect {
        data object Copied : Effect
        data class ShareIntent(val text: String) : Effect
        data class ShowError(val message: String) : Effect
    }
}
