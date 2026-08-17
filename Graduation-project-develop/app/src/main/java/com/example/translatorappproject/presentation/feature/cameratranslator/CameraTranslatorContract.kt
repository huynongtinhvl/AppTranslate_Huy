package com.example.translatorappproject.presentation.feature.cameratranslator

import android.net.Uri
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.model.LanguageItem
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object CameraTranslatorContract {
    data class State(
        val targetLanguage: LanguageItem = LanguageData.LANGUAGE_DEFAULT_TARGET,
        val isFlashOn: Boolean = false,
        val hasCameraPermission: Boolean = false,
        val showLanguagePicker: Boolean = false,
        val isCapturing: Boolean = false
    ) : UiState

    sealed interface Event : UiEvent {
        data object OnToggleFlash : Event
        data object OnCaptureClick : Event
        data class OnPhotoTaken(val uri: Uri) : Event
        data object OnCaptureFailed : Event
        data class OnPermissionResult(val granted: Boolean) : Event
        data object OnChooseTargetLanguage : Event
        data class OnLanguageSelected(val language: LanguageItem) : Event
        data object OnDismissLanguagePicker : Event
        data object OnPickFromGallery : Event
        data class OnGalleryImagePicked(val uri: Uri) : Event
        data object OnBack : Event
    }

    sealed interface Effect : UiEffect {
        data class NavigateToPreview(val imageUri: String) : Effect
        data class ShowError(val message: String) : Effect
        data object RequestCameraPermission : Effect
        data object OpenGallery : Effect
        data object NavigateBack : Effect
    }
}
