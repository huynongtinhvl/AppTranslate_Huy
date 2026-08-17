package com.example.translatorappproject.presentation.feature.cameratranslator

import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.usecase.GetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetTargetLanguageUseCase
import com.example.translatorappproject.presentation.base.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CameraTranslatorViewModel(
    private val getTargetLanguageUseCase: GetTargetLanguageUseCase,
    private val setTargetLanguageUseCase: SetTargetLanguageUseCase
) : MviViewModel<CameraTranslatorContract.State, CameraTranslatorContract.Event, CameraTranslatorContract.Effect>(
    initialState = CameraTranslatorContract.State()
) {

    init {
        getTargetLanguageUseCase()
            .onEach { stored ->
                val resolved = LanguageData.byDisplayName(stored)
                    ?: LanguageData.byCode(stored)
                if (resolved != null) {
                    updateState { copy(targetLanguage = resolved) }
                }
            }
            .launchIn(viewModelScope)
    }

    override fun handleEvent(event: CameraTranslatorContract.Event) {
        when (event) {
            is CameraTranslatorContract.Event.OnToggleFlash -> {
                updateState { copy(isFlashOn = !isFlashOn) }
            }

            is CameraTranslatorContract.Event.OnCaptureClick -> {
                if (!currentState.isCapturing) {
                    updateState { copy(isCapturing = true) }
                }
            }

            is CameraTranslatorContract.Event.OnPhotoTaken -> {
                updateState { copy(isCapturing = false) }
                sendEffect(CameraTranslatorContract.Effect.NavigateToPreview(event.uri.toString()))
            }

            is CameraTranslatorContract.Event.OnCaptureFailed -> {
                updateState { copy(isCapturing = false) }
                sendEffect(CameraTranslatorContract.Effect.ShowError("Capture failed"))
            }

            is CameraTranslatorContract.Event.OnPermissionResult -> {
                updateState { copy(hasCameraPermission = event.granted) }
                if (!event.granted) {
                    sendEffect(CameraTranslatorContract.Effect.ShowError("Camera permission required"))
                }
            }

            is CameraTranslatorContract.Event.OnChooseTargetLanguage -> {
                updateState { copy(showLanguagePicker = true) }
            }

            is CameraTranslatorContract.Event.OnLanguageSelected -> {
                updateState {
                    copy(
                        targetLanguage = event.language,
                        showLanguagePicker = false
                    )
                }
                viewModelScope.launch {
                    setTargetLanguageUseCase(event.language.displayName)
                }
            }

            is CameraTranslatorContract.Event.OnDismissLanguagePicker -> {
                updateState { copy(showLanguagePicker = false) }
            }

            is CameraTranslatorContract.Event.OnPickFromGallery -> {
                sendEffect(CameraTranslatorContract.Effect.OpenGallery)
            }

            is CameraTranslatorContract.Event.OnGalleryImagePicked -> {
                sendEffect(CameraTranslatorContract.Effect.NavigateToPreview(event.uri.toString()))
            }

            is CameraTranslatorContract.Event.OnBack -> {
                sendEffect(CameraTranslatorContract.Effect.NavigateBack)
            }
        }
    }
}
