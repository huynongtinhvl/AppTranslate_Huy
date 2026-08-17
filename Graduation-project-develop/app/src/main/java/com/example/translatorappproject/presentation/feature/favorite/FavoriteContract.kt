package com.example.translatorappproject.presentation.feature.favorite

import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object FavoriteContract {
    data class State(
        val items: List<HistoryItem> = emptyList(),
        val isLoading: Boolean = true,
        val isEmpty: Boolean = true
    ) : UiState

    sealed interface Event : UiEvent {
        data class OnUnfavorite(val id: Long) : Event
        data class OnItemClick(val item: HistoryItem) : Event
    }

    sealed interface Effect : UiEffect {
        data class NavigateToTextTranslator(val item: HistoryItem) : Effect
    }
}
