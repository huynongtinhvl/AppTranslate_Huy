package com.example.translatorappproject.presentation.feature.history

import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.domain.usecase.DeleteAllHistoryUseCase
import com.example.translatorappproject.domain.usecase.DeleteHistoryUseCase
import com.example.translatorappproject.domain.usecase.GetAllHistoryUseCase
import com.example.translatorappproject.domain.usecase.ToggleFavoriteUseCase
import com.example.translatorappproject.presentation.base.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val getAllHistoryUseCase: GetAllHistoryUseCase,
    private val deleteHistoryUseCase: DeleteHistoryUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deleteAllHistoryUseCase: DeleteAllHistoryUseCase
) : MviViewModel<HistoryContract.State, HistoryContract.Event, HistoryContract.Effect>(
    initialState = HistoryContract.State(isLoading = true)
) {
    init {
        getAllHistoryUseCase().onEach { items ->
            updateState { copy(items = items, isLoading = false, isEmpty = items.isEmpty()) }
        }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: HistoryContract.Event) {
        when (event) {
            is HistoryContract.Event.OnDeleteItem -> viewModelScope.launch {
                deleteHistoryUseCase(event.id)
            }
            is HistoryContract.Event.OnToggleFavorite -> viewModelScope.launch {
                toggleFavoriteUseCase(event.id)
            }
            is HistoryContract.Event.OnItemClick ->
                sendEffect(HistoryContract.Effect.NavigateToTextTranslator(event.item))
            is HistoryContract.Event.OnClearAll -> viewModelScope.launch {
                deleteAllHistoryUseCase()
            }
        }
    }
}
