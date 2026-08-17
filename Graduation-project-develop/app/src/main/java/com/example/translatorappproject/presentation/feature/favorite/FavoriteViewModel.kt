package com.example.translatorappproject.presentation.feature.favorite

import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.domain.usecase.GetFavoritesUseCase
import com.example.translatorappproject.domain.usecase.ToggleFavoriteUseCase
import com.example.translatorappproject.presentation.base.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class FavoriteViewModel(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : MviViewModel<FavoriteContract.State, FavoriteContract.Event, FavoriteContract.Effect>(
    initialState = FavoriteContract.State(isLoading = true)
) {
    init {
        getFavoritesUseCase().onEach { items ->
            updateState { copy(items = items, isLoading = false, isEmpty = items.isEmpty()) }
        }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: FavoriteContract.Event) {
        when (event) {
            is FavoriteContract.Event.OnUnfavorite -> viewModelScope.launch {
                toggleFavoriteUseCase(event.id)
            }
            is FavoriteContract.Event.OnItemClick ->
                sendEffect(FavoriteContract.Effect.NavigateToTextTranslator(event.item))
        }
    }
}
