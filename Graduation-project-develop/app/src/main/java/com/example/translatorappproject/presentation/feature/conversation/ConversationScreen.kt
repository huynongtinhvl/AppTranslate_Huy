package com.example.translatorappproject.presentation.feature.conversation

import com.example.translatorappproject.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.presentation.components.ChooseLanguageBottomSheet
import com.example.translatorappproject.presentation.components.LanguageSelectorRow
import com.example.translatorappproject.presentation.components.MicButton
import com.example.translatorappproject.presentation.feature.conversation.components.ConversationMessageCard
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.utils.toast.LocalToastController
import com.example.translatorappproject.utils.manager.rememberMicPermissionRequester
import com.example.translatorappproject.utils.toast.ToastVariant
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun ConversationScreen(
    viewModel: ConversationViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toastController = LocalToastController.current

    val micPermissionSrc = rememberMicPermissionRequester(
        onGranted = {
            viewModel.handleEvent(ConversationContract.Event.OnMicClick(ConversationContract.Side.SRC))
        }
    )
    val micPermissionTarget = rememberMicPermissionRequester(
        onGranted = {
            viewModel.handleEvent(ConversationContract.Event.OnMicClick(ConversationContract.Side.TARGET))
        }
    )

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is ConversationContract.Effect.ShowError ->
                    toastController.showToast(effect.message, ToastVariant.FAILURE)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (state.messages.isEmpty() && state.partialText.isEmpty()) {
                Text(
                    text = stringResource(R.string.click_the_microphone_to_start_a_conversation),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                    color = TranslatorHintText,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.messages.reversed(), key = { it.id }) { item ->
                        ConversationMessageCard(
                            item = item,
                            isPlaying = state.isPlayingMessageId == item.id,
                            onPlay = { isSrcSide ->
                                viewModel.handleEvent(
                                    ConversationContract.Event.OnPlayMessage(item, isSrcSide)
                                )
                            }
                        )
                    }
                }
            }
        }

        if (state.partialText.isNotEmpty()) {
            Text(
                text = state.partialText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                color = TranslatorHintText,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MicButton(
                isListening = state.isListeningSrc,
                onClick = {
                    if (state.isListeningSrc) {
                        viewModel.handleEvent(ConversationContract.Event.OnStopListening)
                    } else {
                        micPermissionSrc.request()
                    }
                },
                size = 64.dp,
                idleColor = com.example.translatorappproject.presentation.theme.TranslatorPrimary
            )
            MicButton(
                isListening = state.isListeningTarget,
                onClick = {
                    if (state.isListeningTarget) {
                        viewModel.handleEvent(ConversationContract.Event.OnStopListening)
                    } else {
                        micPermissionTarget.request()
                    }
                },
                size = 64.dp,
                idleColor = com.example.translatorappproject.presentation.theme.TranslatorOrangeAccent
            )
        }

        LanguageSelectorRow(
            srcLanguage = state.srcLanguage,
            targetLanguage = state.targetLanguage,
            onSrcClick = {
                viewModel.handleEvent(
                    ConversationContract.Event.OnChooseLanguage(ConversationContract.Side.SRC)
                )
            },
            onTargetClick = {
                viewModel.handleEvent(
                    ConversationContract.Event.OnChooseLanguage(ConversationContract.Side.TARGET)
                )
            },
            onSwap = { viewModel.handleEvent(ConversationContract.Event.OnSwap) },
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }

    state.showLanguagePicker?.let { side ->
        val selected = if (side == ConversationContract.Side.SRC) {
            state.srcLanguage
        } else {
            state.targetLanguage
        }
        ChooseLanguageBottomSheet(
            languages = LanguageData.LANGUAGE_LIST,
            selectedLanguage = selected,
            onSelect = {
                viewModel.handleEvent(ConversationContract.Event.OnLanguageSelected(it))
            },
            onDismiss = {
                viewModel.handleEvent(ConversationContract.Event.OnDismissLanguagePicker)
            }
        )
    }
}

@Composable
private fun ConversationPreviewContent(
    state: ConversationContract.State,
    onEvent: (ConversationContract.Event) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (state.messages.isEmpty() && state.partialText.isEmpty()) {
                Text(
                    text = stringResource(R.string.click_the_microphone_to_start_a_conversation),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                    color = TranslatorHintText,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.messages.reversed(), key = { it.id }) { item ->
                        ConversationMessageCard(
                            item = item,
                            isPlaying = state.isPlayingMessageId == item.id,
                            onPlay = { isSrcSide ->
                                onEvent(ConversationContract.Event.OnPlayMessage(item, isSrcSide))
                            }
                        )
                    }
                }
            }
        }

        if (state.partialText.isNotEmpty()) {
            Text(
                text = state.partialText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                color = TranslatorHintText,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MicButton(
                isListening = state.isListeningSrc,
                onClick = {},
                size = 64.dp,
                idleColor = com.example.translatorappproject.presentation.theme.TranslatorPrimary
            )
            MicButton(
                isListening = state.isListeningTarget,
                onClick = {},
                size = 64.dp,
                idleColor = com.example.translatorappproject.presentation.theme.TranslatorOrangeAccent
            )
        }

        LanguageSelectorRow(
            srcLanguage = state.srcLanguage,
            targetLanguage = state.targetLanguage,
            onSrcClick = { onEvent(ConversationContract.Event.OnChooseLanguage(ConversationContract.Side.SRC)) },
            onTargetClick = { onEvent(ConversationContract.Event.OnChooseLanguage(ConversationContract.Side.TARGET)) },
            onSwap = { onEvent(ConversationContract.Event.OnSwap) },
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Conversation - Empty")
@Composable
private fun ConversationEmptyPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        ConversationPreviewContent(
            state = ConversationContract.State(
                srcLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "en", displayName = "English", locale = "en"
                ),
                targetLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "vi", displayName = "Vietnamese", locale = "vi"
                )
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Conversation - With Messages + Listening"
)
@Composable
private fun ConversationWithMessagesPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        ConversationPreviewContent(
            state = ConversationContract.State(
                srcLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "en", displayName = "English", locale = "en"
                ),
                targetLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "vi", displayName = "Vietnamese", locale = "vi"
                ),
                messages = listOf(
                    com.example.translatorappproject.domain.model.ConversationItem(
                        id = 1L,
                        contentSrc = "Hello, how are you?",
                        contentTarget = "Xin chào, bạn khỏe không?",
                        type = com.example.translatorappproject.domain.model.ConversationType.SRC
                    ),
                    com.example.translatorappproject.domain.model.ConversationItem(
                        id = 2L,
                        contentSrc = "I am fine, thank you!",
                        contentTarget = "Tôi ổn, cảm ơn!",
                        type = com.example.translatorappproject.domain.model.ConversationType.TARGET
                    )
                ),
                partialText = "Good morning...",
                isListeningSrc = true
            )
        )
    }
}
