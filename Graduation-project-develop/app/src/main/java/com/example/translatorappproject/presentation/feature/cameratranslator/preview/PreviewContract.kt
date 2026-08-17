package com.example.translatorappproject.presentation.feature.cameratranslator.preview

import android.graphics.Bitmap
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.model.LanguageItem
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object PreviewContract {

    enum class LanguagePickerSide { SRC, TARGET }

    data class State(
        val srcLanguage: LanguageItem = LanguageData.LANGUAGE_DEFAULT_SRC,
        val targetLanguage: LanguageItem = LanguageData.LANGUAGE_DEFAULT_TARGET,
        val originalBitmap: Bitmap? = null,
        val annotatedBitmap: Bitmap? = null,
        val recognizedText: String = "",
        val translatedText: String = "",
        val isProcessing: Boolean = true,
        val isFavorite: Boolean = false,
        val savedHistoryId: Long? = null,
        val showLanguagePicker: LanguagePickerSide? = null
    ) : UiState

    sealed interface Event : UiEvent {
        data class LoadImage(val uri: String) : Event
        data object OnSwap : Event
        data class OnChooseLanguage(val side: LanguagePickerSide) : Event
        data class OnLanguageSelected(val language: LanguageItem) : Event
        data object OnDismissLanguagePicker : Event
        data object OnCopy : Event
        data object OnShare : Event
        data object OnToggleFavorite : Event
        data object OnBack : Event
    }

    sealed interface Effect : UiEffect {
        data object Copied : Effect
        data class ShareIntent(val text: String) : Effect
        data class ShowError(val message: String) : Effect
        data object NavigateBack : Effect
    }
}
