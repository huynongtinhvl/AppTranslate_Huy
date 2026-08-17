package com.example.translatorappproject.presentation.feature.cameratranslator.preview

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.R
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.presentation.components.AppHeaderView
import com.example.translatorappproject.presentation.components.BoxContainer
import com.example.translatorappproject.presentation.components.ChooseLanguageBottomSheet
import com.example.translatorappproject.presentation.components.CopyButton
import com.example.translatorappproject.presentation.components.FavoriteToggle
import com.example.translatorappproject.presentation.components.LanguageSelectorRow
import com.example.translatorappproject.presentation.components.ShareButton
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTextPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTxtTarget
import com.example.translatorappproject.utils.toast.LocalToastController
import com.example.translatorappproject.utils.toast.ToastVariant
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun PreviewScreen(
    imageUri: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PreviewViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toastController = LocalToastController.current

    LaunchedEffect(imageUri) {
        viewModel.handleEvent(PreviewContract.Event.LoadImage(imageUri))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is PreviewContract.Effect.Copied -> {
                    val text = state.translatedText.ifBlank { state.recognizedText }
                    copyToClipboard(context, text)
                    toastController.showToast(
                        context.getString(R.string.toast_copied),
                        ToastVariant.SUCCESS
                    )
                }

                is PreviewContract.Effect.ShareIntent -> shareText(context, effect.text)

                is PreviewContract.Effect.ShowError -> {
                    toastController.showToast(effect.message, ToastVariant.FAILURE)
                }

                is PreviewContract.Effect.NavigateBack -> onBack()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        AppHeaderView(
            title = stringResource(R.string.preview_translate),
            onBack = { viewModel.handleEvent(PreviewContract.Event.OnBack) }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BoxContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
            ) {
                val bitmapToShow = state.annotatedBitmap ?: state.originalBitmap
                if (bitmapToShow != null) {
                    Image(
                        bitmap = bitmapToShow.asImageBitmap(),
                        contentDescription = stringResource(R.string.content_description_preview),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                if (state.isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TranslatorPrimary)
                    }
                }
            }

            LanguageSelectorRow(
                srcLanguage = state.srcLanguage,
                targetLanguage = state.targetLanguage,
                onSrcClick = {
                    viewModel.handleEvent(
                        PreviewContract.Event.OnChooseLanguage(PreviewContract.LanguagePickerSide.SRC)
                    )
                },
                onTargetClick = {
                    viewModel.handleEvent(
                        PreviewContract.Event.OnChooseLanguage(PreviewContract.LanguagePickerSide.TARGET)
                    )
                },
                onSwap = { viewModel.handleEvent(PreviewContract.Event.OnSwap) }
            )

            if (state.recognizedText.isNotBlank() || state.translatedText.isNotBlank()) {
                BoxContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (state.recognizedText.isNotBlank()) {
                            Text(
                                text = state.recognizedText,
                                color = TranslatorTextPrimary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (state.translatedText.isNotBlank()) {
                            Text(
                                text = state.translatedText,
                                color = TranslatorTxtTarget,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CopyButton(onClick = { viewModel.handleEvent(PreviewContract.Event.OnCopy) })
                ShareButton(onClick = { viewModel.handleEvent(PreviewContract.Event.OnShare) })
                FavoriteToggle(
                    isFavorite = state.isFavorite,
                    onClick = { viewModel.handleEvent(PreviewContract.Event.OnToggleFavorite) }
                )
            }
        }
    }

    state.showLanguagePicker?.let { side ->
        val selected = when (side) {
            PreviewContract.LanguagePickerSide.SRC -> state.srcLanguage
            PreviewContract.LanguagePickerSide.TARGET -> state.targetLanguage
        }
        ChooseLanguageBottomSheet(
            languages = LanguageData.LANGUAGE_LIST,
            selectedLanguage = selected,
            onSelect = { language ->
                viewModel.handleEvent(PreviewContract.Event.OnLanguageSelected(language))
            },
            onDismiss = {
                viewModel.handleEvent(PreviewContract.Event.OnDismissLanguagePicker)
            }
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    if (text.isBlank()) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = ClipData.newPlainText("translation", text)
    clipboard?.setPrimaryClip(clip)
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.action_share))
    )
}

// ---------------------------------------------------------------------------
// Preview-only stateless composable
// ---------------------------------------------------------------------------

@Composable
private fun PreviewScreenContent(
    state: PreviewContract.State,
    onEvent: (PreviewContract.Event) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        AppHeaderView(
            title = stringResource(R.string.preview_translate),
            onBack = { onEvent(PreviewContract.Event.OnBack) }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BoxContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE8E8E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Photo",
                        color = TranslatorTextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (state.isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TranslatorPrimary)
                    }
                }
            }

            LanguageSelectorRow(
                srcLanguage = state.srcLanguage,
                targetLanguage = state.targetLanguage,
                onSrcClick = { onEvent(PreviewContract.Event.OnChooseLanguage(PreviewContract.LanguagePickerSide.SRC)) },
                onTargetClick = { onEvent(PreviewContract.Event.OnChooseLanguage(PreviewContract.LanguagePickerSide.TARGET)) },
                onSwap = { onEvent(PreviewContract.Event.OnSwap) }
            )

            if (state.recognizedText.isNotBlank() || state.translatedText.isNotBlank()) {
                BoxContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (state.recognizedText.isNotBlank()) {
                            Text(
                                text = state.recognizedText,
                                color = TranslatorTextPrimary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (state.translatedText.isNotBlank()) {
                            Text(
                                text = state.translatedText,
                                color = TranslatorTxtTarget,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CopyButton(onClick = { onEvent(PreviewContract.Event.OnCopy) })
                ShareButton(onClick = { onEvent(PreviewContract.Event.OnShare) })
                FavoriteToggle(
                    isFavorite = state.isFavorite,
                    onClick = { onEvent(PreviewContract.Event.OnToggleFavorite) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Preview — all-in-one: image placeholder + processing overlay + text results
// + language row + action buttons (copy / share / favorite)
// ---------------------------------------------------------------------------

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Preview Translate - All Components"
)
@Composable
private fun PreviewScreenAllComponentsPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        PreviewScreenContent(
            state = PreviewContract.State(
                srcLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "en", displayName = "English", locale = "en"
                ),
                targetLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "vi", displayName = "Vietnamese", locale = "vi"
                ),
                recognizedText = "Hello, this is a sample recognized text from the camera.",
                translatedText = "Xin chào, đây là văn bản mẫu được nhận dạng từ camera.",
                isProcessing = true,
                isFavorite = true
            )
        )
    }
}
