package com.example.translatorappproject.presentation.feature.conversation

import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.model.ConversationItem
import com.example.translatorappproject.domain.model.LanguageItem
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object ConversationContract {

    enum class Side { SRC, TARGET }

    data class State(
        val messages: List<ConversationItem> = emptyList(),
        val srcLanguage: LanguageItem = LanguageData.LANGUAGE_DEFAULT_SRC,
        val targetLanguage: LanguageItem = LanguageData.LANGUAGE_DEFAULT_TARGET,
        val isListeningSrc: Boolean = false,
        val isListeningTarget: Boolean = false,
        val partialText: String = "",
        val partialSide: Side? = null,
        val isTranslating: Boolean = false,
        val showLanguagePicker: Side? = null,
        val isPlayingMessageId: Long? = null
    ) : UiState

    sealed interface Event : UiEvent {
        data class OnMicClick(val side: Side) : Event
        data object OnStopListening : Event
        data class OnChooseLanguage(val side: Side) : Event
        data class OnLanguageSelected(val language: LanguageItem) : Event
        data object OnDismissLanguagePicker : Event
        data object OnSwap : Event
        data object OnClearMessages : Event
        data class OnPlayMessage(val item: ConversationItem, val playSrc: Boolean) : Event
    }

    sealed interface Effect : UiEffect {
        data class ShowError(val message: String) : Effect
    }
}
