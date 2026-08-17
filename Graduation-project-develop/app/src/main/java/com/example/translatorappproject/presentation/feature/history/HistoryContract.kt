package com.example.translatorappproject.presentation.feature.history

import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object HistoryContract {
    data class State(
        val items: List<HistoryItem> = emptyList(),
        val isLoading: Boolean = false,
        val isEmpty: Boolean = true
    ) : UiState

    sealed interface Event : UiEvent {
        data class OnDeleteItem(val id: Long) : Event
        data class OnToggleFavorite(val id: Long) : Event
        data class OnItemClick(val item: HistoryItem) : Event
        data object OnClearAll : Event
    }

    sealed interface Effect : UiEffect {
        data class NavigateToTextTranslator(val item: HistoryItem) : Effect
        data class ShowError(val message: String) : Effect
    }
}
