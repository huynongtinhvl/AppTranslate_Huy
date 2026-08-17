package com.example.translatorappproject.presentation.feature.history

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.translatorappproject.presentation.theme.toastMainErrorColor
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun HistoryScreen(
    onNavigateToTextTranslator: (HistoryItem) -> Unit = {},
    viewModel: HistoryViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HistoryContract.Effect.NavigateToTextTranslator ->
                    onNavigateToTextTranslator(effect.item)
                is HistoryContract.Effect.ShowError -> {}
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TranslatorPrimary)
            }
            state.isEmpty -> EmptyHistoryView(Modifier.fillMaxSize())
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    SwipeToDeleteRow(
                        onDismissed = {
                            viewModel.handleEvent(HistoryContract.Event.OnDeleteItem(item.id))
                        }
                    ) {
                        HistoryItemCard(
                            item = item,
                            onClick = {
                                viewModel.handleEvent(HistoryContract.Event.OnItemClick(item))
                            },
                            onToggleFavorite = {
                                viewModel.handleEvent(
                                    HistoryContract.Event.OnToggleFavorite(item.id)
                                )
                            },
                            onDelete = {
                                viewModel.handleEvent(HistoryContract.Event.OnDeleteItem(item.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToDeleteRow(
    onDismissed: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart ||
                value == SwipeToDismissBoxValue.StartToEnd
            ) {
                onDismissed()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(toastMainErrorColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_image),
                    contentDescription = stringResource(R.string.action_delete),
                    tint = Color.White
                )
            }
        },
        content = { content() }
    )
}

@Composable
private fun EmptyHistoryView(modifier: Modifier = Modifier) {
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
            text = stringResource(R.string.empty_history),
            style = MaterialTheme.typography.titleMedium,
            color = TranslatorTextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.empty_history_description),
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
private fun HistoryPreviewContent(
    state: HistoryContract.State,
    onEvent: (HistoryContract.Event) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TranslatorPrimary)
            }
            state.isEmpty -> EmptyHistoryView(Modifier.fillMaxSize())
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    com.example.translatorappproject.presentation.feature.history.components.HistoryItemCard(
                        item = item,
                        onClick = { onEvent(HistoryContract.Event.OnItemClick(item)) },
                        onToggleFavorite = { onEvent(HistoryContract.Event.OnToggleFavorite(item.id)) },
                        onDelete = { onEvent(HistoryContract.Event.OnDeleteItem(item.id)) }
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "History - Empty")
@Composable
private fun HistoryEmptyPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        HistoryPreviewContent(
            state = HistoryContract.State(isLoading = false, isEmpty = true)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "History - Loading")
@Composable
private fun HistoryLoadingPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        HistoryPreviewContent(
            state = HistoryContract.State(isLoading = true, isEmpty = false)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "History - With Items")
@Composable
private fun HistoryWithItemsPreview() {
    val fakeItems = listOf(
        com.example.translatorappproject.domain.model.HistoryItem(
            id = 1L,
            inputText = "Hello world",
            outputText = "Xin chào thế giới",
            srcLanguage = "en",
            targetLanguage = "vi",
            isFavorite = false
        ),
        com.example.translatorappproject.domain.model.HistoryItem(
            id = 2L,
            inputText = "Good morning",
            outputText = "Chào buổi sáng",
            srcLanguage = "en",
            targetLanguage = "vi",
            isFavorite = true
        ),
        com.example.translatorappproject.domain.model.HistoryItem(
            id = 3L,
            inputText = "Thank you very much",
            outputText = "Cảm ơn bạn rất nhiều",
            srcLanguage = "en",
            targetLanguage = "vi",
            isFavorite = false
        )
    )
    com.example.translatorappproject.presentation.theme.AppTheme {
        HistoryPreviewContent(
            state = HistoryContract.State(items = fakeItems, isLoading = false, isEmpty = false)
        )
    }
}
