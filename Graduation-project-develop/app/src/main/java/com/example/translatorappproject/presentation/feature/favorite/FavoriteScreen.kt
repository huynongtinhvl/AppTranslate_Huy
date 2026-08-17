package com.example.translatorappproject.presentation.feature.favorite

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.R
import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.presentation.feature.history.components.HistoryItemCard
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTextPrimary
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavoriteScreen(
    onNavigateToTextTranslator: (HistoryItem) -> Unit = {},
    viewModel: FavoriteViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is FavoriteContract.Effect.NavigateToTextTranslator ->
                    onNavigateToTextTranslator(effect.item)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {
            state.isLoading -> CircularProgressIndicator(
                color = TranslatorPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
            state.isEmpty -> EmptyFavoriteView(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        onClick = {
                            viewModel.handleEvent(FavoriteContract.Event.OnItemClick(item))
                        },
                        onToggleFavorite = {
                            viewModel.handleEvent(FavoriteContract.Event.OnUnfavorite(item.id))
                        },
                        onDelete = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoriteView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_empty),
            contentDescription = null,
            tint = TranslatorHintText,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.empty_favorite),
            style = MaterialTheme.typography.titleMedium,
            color = TranslatorTextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.empty_favorite_description),
            style = MaterialTheme.typography.bodySmall,
            color = TranslatorHintText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        )
    }
}

@Composable
private fun FavoritePreviewContent(
    state: FavoriteContract.State,
    onEvent: (FavoriteContract.Event) -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {
            state.isLoading -> CircularProgressIndicator(
                color = TranslatorPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
            state.isEmpty -> EmptyFavoriteView(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        onClick = { onEvent(FavoriteContract.Event.OnItemClick(item)) },
                        onToggleFavorite = { onEvent(FavoriteContract.Event.OnUnfavorite(item.id)) },
                        onDelete = {}
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Favorite - Loading"
)
@Composable
private fun FavoriteLoadingPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        FavoritePreviewContent(
            state = FavoriteContract.State(isLoading = true, isEmpty = false)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Favorite - Empty")
@Composable
private fun FavoriteEmptyPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        FavoritePreviewContent(
            state = FavoriteContract.State(isLoading = false, isEmpty = true)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Favorite - With Items")
@Composable
private fun FavoriteWithItemsPreview() {
    val fakeItems = listOf(
        HistoryItem(
            id = 1L,
            inputText = "Hello world",
            outputText = "Xin chào thế giới",
            srcLanguage = "en",
            targetLanguage = "vi",
            isFavorite = true
        ),
        HistoryItem(
            id = 2L,
            inputText = "Good morning",
            outputText = "Chào buổi sáng",
            srcLanguage = "en",
            targetLanguage = "vi",
            isFavorite = true
        ),
        HistoryItem(
            id = 3L,
            inputText = "See you later",
            outputText = "Hẹn gặp lại",
            srcLanguage = "en",
            targetLanguage = "vi",
            isFavorite = true
        )
    )
    com.example.translatorappproject.presentation.theme.AppTheme {
        FavoritePreviewContent(
            state = FavoriteContract.State(items = fakeItems, isLoading = false, isEmpty = false)
        )
    }
}
