package com.example.translatorappproject.presentation.feature.cameratranslator.preview

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.usecase.AddHistoryUseCase
import com.example.translatorappproject.domain.usecase.GetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.GetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SwapLanguagesUseCase
import com.example.translatorappproject.domain.usecase.ToggleFavoriteUseCase
import com.example.translatorappproject.domain.usecase.TranslateImageUseCase
import com.example.translatorappproject.presentation.base.MviViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PreviewViewModel(
    private val context: Context,
    private val translateImageUseCase: TranslateImageUseCase,
    private val getSourceLanguageUseCase: GetSourceLanguageUseCase,
    private val getTargetLanguageUseCase: GetTargetLanguageUseCase,
    private val setSourceLanguageUseCase: SetSourceLanguageUseCase,
    private val setTargetLanguageUseCase: SetTargetLanguageUseCase,
    private val swapLanguagesUseCase: SwapLanguagesUseCase,
    private val addHistoryUseCase: AddHistoryUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : MviViewModel<PreviewContract.State, PreviewContract.Event, PreviewContract.Effect>(
    initialState = PreviewContract.State()
) {

    init {
        combine(
            getSourceLanguageUseCase(),
            getTargetLanguageUseCase()
        ) { src, target -> src to target }
            .onEach { (srcName, targetName) ->
                val srcLang = LanguageData.byDisplayName(srcName)
                    ?: LanguageData.byCode(srcName)
                val targetLang = LanguageData.byDisplayName(targetName)
                    ?: LanguageData.byCode(targetName)
                updateState {
                    copy(
                        srcLanguage = srcLang ?: srcLanguage,
                        targetLanguage = targetLang ?: targetLanguage
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun handleEvent(event: PreviewContract.Event) {
        when (event) {
            is PreviewContract.Event.LoadImage -> processImage(event.uri)

            is PreviewContract.Event.OnSwap -> {
                viewModelScope.launch { swapLanguagesUseCase() }
            }

            is PreviewContract.Event.OnChooseLanguage -> {
                updateState { copy(showLanguagePicker = event.side) }
            }

            is PreviewContract.Event.OnLanguageSelected -> {
                val side = currentState.showLanguagePicker
                updateState { copy(showLanguagePicker = null) }
                viewModelScope.launch {
                    when (side) {
                        PreviewContract.LanguagePickerSide.SRC ->
                            setSourceLanguageUseCase(event.language.displayName)

                        PreviewContract.LanguagePickerSide.TARGET ->
                            setTargetLanguageUseCase(event.language.displayName)

                        null -> Unit
                    }
                }
                if (side == PreviewContract.LanguagePickerSide.TARGET &&
                    currentState.originalBitmap != null
                ) {
                    // đổi target lang → retranslate từ bitmap gốc
                    val original = currentState.originalBitmap!!
                    reprocess(original, event.language.code)
                }
            }

            is PreviewContract.Event.OnDismissLanguagePicker -> {
                updateState { copy(showLanguagePicker = null) }
            }

            is PreviewContract.Event.OnCopy -> {
                sendEffect(PreviewContract.Effect.Copied)
            }

            is PreviewContract.Event.OnShare -> {
                val text = currentState.translatedText.ifBlank { currentState.recognizedText }
                if (text.isNotBlank()) {
                    sendEffect(PreviewContract.Effect.ShareIntent(text))
                }
            }

            is PreviewContract.Event.OnToggleFavorite -> {
                val historyId = currentState.savedHistoryId
                if (historyId != null) {
                    updateState { copy(isFavorite = !isFavorite) }
                    viewModelScope.launch { toggleFavoriteUseCase(historyId) }
                }
            }

            is PreviewContract.Event.OnBack -> {
                sendEffect(PreviewContract.Effect.NavigateBack)
            }
        }
    }

    private fun processImage(uri: String) {
        viewModelScope.launch {
            updateState { copy(isProcessing = true) }
            try {
                val bitmap = withContext(Dispatchers.IO) { loadBitmapFromUri(Uri.parse(uri)) }
                updateState { copy(originalBitmap = bitmap) }

                val targetCode = currentState.targetLanguage.code
                val result = translateImageUseCase(bitmap, targetCode)

                updateState {
                    copy(
                        annotatedBitmap = result.annotatedBitmap,
                        recognizedText = result.recognizedText,
                        translatedText = result.translatedText,
                        isProcessing = false
                    )
                }

                if (result.translatedText.isNotBlank()) {
                    val id = addHistoryUseCase(
                        HistoryItem(
                            inputText = result.recognizedText,
                            outputText = result.translatedText,
                            srcLanguage = "Auto",
                            targetLanguage = currentState.targetLanguage.displayName
                        )
                    )
                    updateState { copy(savedHistoryId = id) }
                }
            } catch (e: Exception) {
                updateState { copy(isProcessing = false) }
                sendEffect(
                    PreviewContract.Effect.ShowError(
                        e.message ?: "Image processing failed"
                    )
                )
            }
        }
    }

    private fun reprocess(bitmap: Bitmap, targetCode: String) {
        viewModelScope.launch {
            updateState { copy(isProcessing = true) }
            try {
                val result = translateImageUseCase(bitmap, targetCode)
                updateState {
                    copy(
                        annotatedBitmap = result.annotatedBitmap,
                        recognizedText = result.recognizedText,
                        translatedText = result.translatedText,
                        isProcessing = false
                    )
                }
            } catch (e: Exception) {
                updateState { copy(isProcessing = false) }
                sendEffect(
                    PreviewContract.Effect.ShowError(
                        e.message ?: "Image processing failed"
                    )
                )
            }
        }
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: throw IllegalStateException("Cannot read image from $uri")
    }
}
