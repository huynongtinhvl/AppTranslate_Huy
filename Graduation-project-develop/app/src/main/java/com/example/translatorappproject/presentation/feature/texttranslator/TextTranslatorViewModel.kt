package com.example.translatorappproject.presentation.feature.texttranslator

import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.domain.model.LanguageItem
import com.example.translatorappproject.domain.port.SpeechEvent
import com.example.translatorappproject.domain.port.SpeechRecognizerPort
import com.example.translatorappproject.domain.port.TextToSpeechPort
import com.example.translatorappproject.domain.port.TtsEvent
import com.example.translatorappproject.domain.usecase.AddHistoryUseCase
import com.example.translatorappproject.domain.usecase.GetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.GetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SwapLanguagesUseCase
import com.example.translatorappproject.domain.usecase.ToggleFavoriteUseCase
import com.example.translatorappproject.domain.usecase.TranslateTextUseCase
import com.example.translatorappproject.presentation.base.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.Locale

class TextTranslatorViewModel(
    private val translateTextUseCase: TranslateTextUseCase,
    private val addHistoryUseCase: AddHistoryUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getSrcLangUseCase: GetSourceLanguageUseCase,
    private val getTargetLangUseCase: GetTargetLanguageUseCase,
    private val setSrcLangUseCase: SetSourceLanguageUseCase,
    private val setTargetLangUseCase: SetTargetLanguageUseCase,
    private val swapLanguagesUseCase: SwapLanguagesUseCase,
    private val speechRecognizer: SpeechRecognizerPort,
    private val textToSpeech: TextToSpeechPort
) : MviViewModel<TextTranslatorContract.State, TextTranslatorContract.Event, TextTranslatorContract.Effect>(
    initialState = TextTranslatorContract.State(
        srcLanguage = LanguageData.LANGUAGE_DEFAULT_SRC,
        targetLanguage = LanguageData.LANGUAGE_DEFAULT_TARGET
    )
) {
    init {
        getSrcLangUseCase().onEach { value ->
            val lang = LanguageData.byCode(value) ?: LanguageData.byDisplayName(value)
            lang?.let { updateState { copy(srcLanguage = it) } }
        }.launchIn(viewModelScope)

        getTargetLangUseCase().onEach { value ->
            val lang = LanguageData.byCode(value) ?: LanguageData.byDisplayName(value)
            lang?.let { updateState { copy(targetLanguage = it) } }
        }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: TextTranslatorContract.Event) {
        when (event) {
            is TextTranslatorContract.Event.OnInputChange -> updateState {
                copy(inputText = event.text, translatedText = "")
            }

            is TextTranslatorContract.Event.OnTranslate -> translate()
            is TextTranslatorContract.Event.OnSwap -> swap()
            is TextTranslatorContract.Event.OnChooseLanguage -> updateState {
                copy(showLanguagePicker = event.side)
            }

            is TextTranslatorContract.Event.OnLanguageSelected -> selectLanguage(event.language)
            is TextTranslatorContract.Event.OnDismissLanguagePicker -> updateState {
                copy(showLanguagePicker = null)
            }

            is TextTranslatorContract.Event.OnMicClick -> startListening()
            is TextTranslatorContract.Event.OnStopListening -> stopListening()
            is TextTranslatorContract.Event.OnVolumeClick -> speak(event.side)
            is TextTranslatorContract.Event.OnCopy -> sendEffect(TextTranslatorContract.Effect.Copied)
            is TextTranslatorContract.Event.OnShare -> sendEffect(
                TextTranslatorContract.Effect.ShareIntent(currentState.translatedText)
            )

            is TextTranslatorContract.Event.OnToggleFavorite -> toggleFavorite()
            is TextTranslatorContract.Event.OnPrefill -> prefill(event.item)
        }
    }

    private fun translate() {
        val text = currentState.inputText.trim()
        if (text.isBlank()) return
        viewModelScope.launch {
            updateState { copy(isTranslating = true) }
            try {
                val result = translateTextUseCase(
                    text,
                    currentState.srcLanguage.code,
                    currentState.targetLanguage.code
                )
                updateState { copy(translatedText = result, isTranslating = false) }
                if (result.isNotBlank()) {
                    val item = HistoryItem(
                        inputText = text,
                        outputText = result,
                        srcLanguage = currentState.srcLanguage.displayName,
                        targetLanguage = currentState.targetLanguage.displayName
                    )
                    val id = addHistoryUseCase(item)
                    updateState {
                        copy(currentItem = item.copy(id = id), isFavorite = false)
                    }
                }
            } catch (e: Exception) {
                updateState { copy(isTranslating = false) }
                sendEffect(
                    TextTranslatorContract.Effect.ShowError(e.message ?: "Translation failed")
                )
            }
        }
    }

    private fun swap() {
        val src = currentState.srcLanguage
        val target = currentState.targetLanguage
        updateState {
            copy(
                srcLanguage = target,
                targetLanguage = src,
                inputText = translatedText,
                translatedText = inputText
            )
        }
        viewModelScope.launch { swapLanguagesUseCase() }
    }

    private fun selectLanguage(language: LanguageItem) {
        val side = currentState.showLanguagePicker ?: return
        viewModelScope.launch {
            when (side) {
                TextTranslatorContract.LanguagePickerSide.SRC -> {
                    updateState { copy(srcLanguage = language, showLanguagePicker = null) }
                    setSrcLangUseCase(language.displayName)
                }

                TextTranslatorContract.LanguagePickerSide.TARGET -> {
                    updateState { copy(targetLanguage = language, showLanguagePicker = null) }
                    setTargetLangUseCase(language.displayName)
                }
            }
        }
    }

    private fun startListening() {
        if (currentState.isListening) return
        updateState { copy(isListening = true) }
        speechRecognizer.listen(Locale.forLanguageTag(currentState.srcLanguage.locale))
            .onEach { event ->
                when (event) {
                    is SpeechEvent.Partial -> updateState { copy(inputText = event.text) }
                    is SpeechEvent.Final -> {
                        updateState { copy(inputText = event.text, isListening = false) }
                        translate()
                    }

                    is SpeechEvent.Error -> {
                        updateState { copy(isListening = false) }
                        sendEffect(TextTranslatorContract.Effect.ShowError(event.message))
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun stopListening() {
        speechRecognizer.stop()
        updateState { copy(isListening = false) }
    }

    private fun speak(side: TextTranslatorContract.LanguagePickerSide) {
        val text = if (side == TextTranslatorContract.LanguagePickerSide.SRC) {
            currentState.inputText
        } else {
            currentState.translatedText
        }
        val lang = if (side == TextTranslatorContract.LanguagePickerSide.SRC) {
            currentState.srcLanguage
        } else {
            currentState.targetLanguage
        }
        if (text.isBlank()) return
        textToSpeech.speak(text, Locale.forLanguageTag(lang.locale)).onEach { event ->
            when (event) {
                is TtsEvent.Start -> updateState {
                    if (side == TextTranslatorContract.LanguagePickerSide.SRC) {
                        copy(isPlayingSrc = true)
                    } else {
                        copy(isPlayingTarget = true)
                    }
                }

                is TtsEvent.Done -> updateState {
                    if (side == TextTranslatorContract.LanguagePickerSide.SRC) {
                        copy(isPlayingSrc = false)
                    } else {
                        copy(isPlayingTarget = false)
                    }
                }

                is TtsEvent.Error -> {
                    updateState { copy(isPlayingSrc = false, isPlayingTarget = false) }
                    sendEffect(TextTranslatorContract.Effect.ShowError(event.message))
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun toggleFavorite() {
        val item = currentState.currentItem ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(item.id)
            updateState { copy(isFavorite = !isFavorite) }
        }
    }

    private fun prefill(item: HistoryItem) {
        updateState {
            copy(
                inputText = item.inputText,
                translatedText = item.outputText,
                currentItem = item,
                isFavorite = item.isFavorite,
                srcLanguage = LanguageData.byDisplayName(item.srcLanguage) ?: srcLanguage,
                targetLanguage = LanguageData.byDisplayName(item.targetLanguage) ?: targetLanguage
            )
        }
    }
}
