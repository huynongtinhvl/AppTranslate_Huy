package com.example.translatorappproject.presentation.feature.texttranslator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.R
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.presentation.components.BoxContainer
import com.example.translatorappproject.presentation.components.ChooseLanguageBottomSheet
import com.example.translatorappproject.presentation.components.CopyButton
import com.example.translatorappproject.presentation.components.FavoriteToggle
import com.example.translatorappproject.presentation.components.LanguageSelectorRow
import com.example.translatorappproject.presentation.components.MicButton
import com.example.translatorappproject.presentation.components.ShareButton
import com.example.translatorappproject.presentation.components.VolumeButton
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTxtSrc
import com.example.translatorappproject.presentation.theme.TranslatorTxtTarget
import com.example.translatorappproject.utils.manager.rememberMicPermissionRequester
import com.example.translatorappproject.utils.toast.LocalToastController
import com.example.translatorappproject.utils.toast.ToastVariant
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun TextTranslatorScreen(
    viewModel: TextTranslatorViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val toastController = LocalToastController.current
    val copiedMsg = stringResource(R.string.toast_copied)
    val shareTitle = stringResource(R.string.action_share)

    val micPermission = rememberMicPermissionRequester(
        onGranted = { viewModel.handleEvent(TextTranslatorContract.Event.OnMicClick) }
    )

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is TextTranslatorContract.Effect.Copied -> {
                    val clipboard =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("translation", state.translatedText)
                    )
                    toastController.showToast(copiedMsg, ToastVariant.SUCCESS)
                }

                is TextTranslatorContract.Effect.ShareIntent -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    context.startActivity(Intent.createChooser(intent, shareTitle))
                }

                is TextTranslatorContract.Effect.ShowError -> {
                    toastController.showToast(effect.message, ToastVariant.FAILURE)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LanguageSelectorRow(
            srcLanguage = state.srcLanguage,
            targetLanguage = state.targetLanguage,
            onSrcClick = {
                viewModel.handleEvent(
                    TextTranslatorContract.Event.OnChooseLanguage(
                        TextTranslatorContract.LanguagePickerSide.SRC
                    )
                )
            },
            onTargetClick = {
                viewModel.handleEvent(
                    TextTranslatorContract.Event.OnChooseLanguage(
                        TextTranslatorContract.LanguagePickerSide.TARGET
                    )
                )
            },
            onSwap = { viewModel.handleEvent(TextTranslatorContract.Event.OnSwap) }
        )

        BoxContainer(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.srcLanguage.displayName,
                        color = TranslatorTxtSrc,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        )
                    )
                    if (state.inputText.isNotBlank()) {
                        VolumeButton(
                            isPlaying = state.isPlayingSrc,
                            onClick = {
                                viewModel.handleEvent(
                                    TextTranslatorContract.Event.OnVolumeClick(
                                        TextTranslatorContract.LanguagePickerSide.SRC
                                    )
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                BasicTextField(
                    value = state.inputText,
                    onValueChange = {
                        viewModel.handleEvent(TextTranslatorContract.Event.OnInputChange(it))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp),
                    textStyle = TextStyle(fontSize = 16.sp, color = TranslatorTxtSrc),
                    cursorBrush = SolidColor(TranslatorTxtSrc),
                    decorationBox = { inner ->
                        if (state.inputText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.hint_input_text),
                                color = TranslatorHintText
                            )
                        }
                        inner()
                    }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MicButton(
                        isListening = state.isListening,
                        onClick = {
                            if (state.isListening) {
                                viewModel.handleEvent(TextTranslatorContract.Event.OnStopListening)
                            } else {
                                micPermission.request()
                            }
                        },
                        size = 44.dp
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { viewModel.handleEvent(TextTranslatorContract.Event.OnTranslate) },
                        modifier = Modifier.height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TranslatorPrimary),
                        enabled = state.inputText.isNotBlank() && !state.isTranslating,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
                    ) {
                        if (state.isTranslating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                stringResource(R.string.action_translate),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        if (state.translatedText.isNotEmpty()) {
            BoxContainer(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        text = state.translatedText,
                        color = TranslatorTxtTarget,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VolumeButton(
                            isPlaying = state.isPlayingTarget,
                            onClick = {
                                viewModel.handleEvent(
                                    TextTranslatorContract.Event.OnVolumeClick(
                                        TextTranslatorContract.LanguagePickerSide.TARGET
                                    )
                                )
                            }
                        )
                        CopyButton(
                            onClick = { viewModel.handleEvent(TextTranslatorContract.Event.OnCopy) }
                        )
                        ShareButton(
                            onClick = { viewModel.handleEvent(TextTranslatorContract.Event.OnShare) }
                        )
                        Spacer(Modifier.weight(1f))
                        FavoriteToggle(
                            isFavorite = state.isFavorite,
                            onClick = {
                                viewModel.handleEvent(TextTranslatorContract.Event.OnToggleFavorite)
                            }
                        )
                    }
                }
            }
        }
    }

    if (state.showLanguagePicker != null) {
        val selected = if (state.showLanguagePicker == TextTranslatorContract.LanguagePickerSide.SRC) {
            state.srcLanguage
        } else {
            state.targetLanguage
        }
        ChooseLanguageBottomSheet(
            languages = LanguageData.LANGUAGE_LIST,
            selectedLanguage = selected,
            onSelect = {
                viewModel.handleEvent(TextTranslatorContract.Event.OnLanguageSelected(it))
            },
            onDismiss = {
                viewModel.handleEvent(TextTranslatorContract.Event.OnDismissLanguagePicker)
            }
        )
    }
}

@Composable
private fun TextTranslatorPreviewContent(
    state: TextTranslatorContract.State,
    onEvent: (TextTranslatorContract.Event) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LanguageSelectorRow(
            srcLanguage = state.srcLanguage,
            targetLanguage = state.targetLanguage,
            onSrcClick = {
                onEvent(TextTranslatorContract.Event.OnChooseLanguage(TextTranslatorContract.LanguagePickerSide.SRC))
            },
            onTargetClick = {
                onEvent(TextTranslatorContract.Event.OnChooseLanguage(TextTranslatorContract.LanguagePickerSide.TARGET))
            },
            onSwap = { onEvent(TextTranslatorContract.Event.OnSwap) }
        )

        BoxContainer(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.srcLanguage.displayName,
                        color = TranslatorTxtSrc,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        )
                    )
                    if (state.inputText.isNotBlank()) {
                        VolumeButton(
                            isPlaying = state.isPlayingSrc,
                            onClick = {
                                onEvent(TextTranslatorContract.Event.OnVolumeClick(TextTranslatorContract.LanguagePickerSide.SRC))
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                BasicTextField(
                    value = state.inputText,
                    onValueChange = { onEvent(TextTranslatorContract.Event.OnInputChange(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp),
                    textStyle = TextStyle(fontSize = 16.sp, color = TranslatorTxtSrc),
                    cursorBrush = SolidColor(TranslatorTxtSrc),
                    decorationBox = { inner ->
                        if (state.inputText.isEmpty()) {
                            Text(text = stringResource(R.string.hint_input_text), color = TranslatorHintText)
                        }
                        inner()
                    }
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MicButton(
                        isListening = state.isListening,
                        onClick = {},
                        size = 44.dp
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { onEvent(TextTranslatorContract.Event.OnTranslate) },
                        modifier = Modifier.height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TranslatorPrimary),
                        enabled = state.inputText.isNotBlank() && !state.isTranslating,
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        if (state.isTranslating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(stringResource(R.string.action_translate), color = Color.White)
                        }
                    }
                }
            }
        }

        if (state.translatedText.isNotEmpty()) {
            BoxContainer(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        text = state.translatedText,
                        color = TranslatorTxtTarget,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                        VolumeButton(
                            isPlaying = state.isPlayingTarget,
                            onClick = {
                                onEvent(TextTranslatorContract.Event.OnVolumeClick(TextTranslatorContract.LanguagePickerSide.TARGET))
                            }
                        )
                        CopyButton(onClick = { onEvent(TextTranslatorContract.Event.OnCopy) })
                        ShareButton(onClick = { onEvent(TextTranslatorContract.Event.OnShare) })
                        Spacer(Modifier.weight(1f))
                        FavoriteToggle(
                            isFavorite = state.isFavorite,
                            onClick = { onEvent(TextTranslatorContract.Event.OnToggleFavorite) }
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "TextTranslator - Empty")
@Composable
private fun TextTranslatorEmptyPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        TextTranslatorPreviewContent(
            state = TextTranslatorContract.State(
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

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "TextTranslator - With Translation")
@Composable
private fun TextTranslatorWithTranslationPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        TextTranslatorPreviewContent(
            state = TextTranslatorContract.State(
                srcLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "en", displayName = "English", locale = "en"
                ),
                targetLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "vi", displayName = "Vietnamese", locale = "vi"
                ),
                inputText = "Hello world",
                translatedText = "Xin chào thế giới",
                isFavorite = false
            )
        )
    }
}
