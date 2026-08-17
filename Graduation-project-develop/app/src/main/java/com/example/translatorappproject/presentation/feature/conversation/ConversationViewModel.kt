package com.example.translatorappproject.presentation.feature.conversation

import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.domain.model.ConversationItem
import com.example.translatorappproject.domain.model.ConversationType
import com.example.translatorappproject.domain.model.LanguageItem
import com.example.translatorappproject.domain.port.SpeechEvent
import com.example.translatorappproject.domain.port.SpeechRecognizerPort
import com.example.translatorappproject.domain.port.TextToSpeechPort
import com.example.translatorappproject.domain.port.TtsEvent
import com.example.translatorappproject.domain.usecase.GetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.GetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetSourceLanguageUseCase
import com.example.translatorappproject.domain.usecase.SetTargetLanguageUseCase
import com.example.translatorappproject.domain.usecase.SwapLanguagesUseCase
import com.example.translatorappproject.domain.usecase.TranslateTextUseCase
import com.example.translatorappproject.presentation.base.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class ConversationViewModel(
    private val translateTextUseCase: TranslateTextUseCase,
    private val getSourceLanguageUseCase: GetSourceLanguageUseCase,
    private val getTargetLanguageUseCase: GetTargetLanguageUseCase,
    private val setSourceLanguageUseCase: SetSourceLanguageUseCase,
    private val setTargetLanguageUseCase: SetTargetLanguageUseCase,
    private val swapLanguagesUseCase: SwapLanguagesUseCase,
    private val speechRecognizerPort: SpeechRecognizerPort,
    private val textToSpeechPort: TextToSpeechPort
) : MviViewModel<ConversationContract.State, ConversationContract.Event, ConversationContract.Effect>(
    initialState = ConversationContract.State()
) {

    private var listeningJob: Job? = null
    private var ttsJob: Job? = null

    init {
        observeLanguages()
    }

    private fun observeLanguages() {
        viewModelScope.launch {
            getSourceLanguageUseCase().collectLatest { code ->
                val lang = LanguageData.byCode(code) ?: LanguageData.LANGUAGE_DEFAULT_SRC
                updateState { copy(srcLanguage = lang) }
            }
        }
        viewModelScope.launch {
            getTargetLanguageUseCase().collectLatest { code ->
                val lang = LanguageData.byCode(code) ?: LanguageData.LANGUAGE_DEFAULT_TARGET
                updateState { copy(targetLanguage = lang) }
            }
        }
    }

    override fun handleEvent(event: ConversationContract.Event) {
        when (event) {
            is ConversationContract.Event.OnMicClick -> startListening(event.side)
            ConversationContract.Event.OnStopListening -> stopListening()
            is ConversationContract.Event.OnChooseLanguage ->
                updateState { copy(showLanguagePicker = event.side) }

            is ConversationContract.Event.OnLanguageSelected ->
                applyLanguageSelection(event.language)

            ConversationContract.Event.OnDismissLanguagePicker ->
                updateState { copy(showLanguagePicker = null) }

            ConversationContract.Event.OnSwap -> swapLanguages()
            ConversationContract.Event.OnClearMessages ->
                updateState { copy(messages = emptyList()) }

            is ConversationContract.Event.OnPlayMessage ->
                playMessage(event.item, event.playSrc)
        }
    }

    private fun startListening(side: ConversationContract.Side) {
        listeningJob?.cancel()
        speechRecognizerPort.stop()

        val locale = when (side) {
            ConversationContract.Side.SRC -> Locale.forLanguageTag(currentState.srcLanguage.locale)
            ConversationContract.Side.TARGET -> Locale.forLanguageTag(currentState.targetLanguage.locale)
        }

        updateState {
            copy(
                isListeningSrc = side == ConversationContract.Side.SRC,
                isListeningTarget = side == ConversationContract.Side.TARGET,
                partialText = "",
                partialSide = side
            )
        }

        listeningJob = viewModelScope.launch {
            speechRecognizerPort.listen(locale)
                .catch { throwable ->
                    resetListeningState()
                    sendEffect(
                        ConversationContract.Effect.ShowError(
                            throwable.message ?: "Speech recognition failed"
                        )
                    )
                }
                .collect { event ->
                    when (event) {
                        is SpeechEvent.Partial -> updateState { copy(partialText = event.text) }
                        is SpeechEvent.Final -> handleFinalSpeech(side, event.text)
                        is SpeechEvent.Error -> {
                            resetListeningState()
                            sendEffect(ConversationContract.Effect.ShowError(event.message))
                        }
                    }
                }
        }
    }

    private fun stopListening() {
        listeningJob?.cancel()
        listeningJob = null
        speechRecognizerPort.stop()
        resetListeningState()
    }

    private fun resetListeningState() {
        updateState {
            copy(
                isListeningSrc = false,
                isListeningTarget = false,
                partialText = "",
                partialSide = null
            )
        }
    }

    private fun handleFinalSpeech(side: ConversationContract.Side, text: String) {
        if (text.isBlank()) {
            resetListeningState()
            return
        }
        val src = currentState.srcLanguage
        val target = currentState.targetLanguage
        val (sourceLang, targetLang, conversationType) = when (side) {
            ConversationContract.Side.SRC -> Triple(src, target, ConversationType.SRC)
            ConversationContract.Side.TARGET -> Triple(target, src, ConversationType.TARGET)
        }

        updateState { copy(isTranslating = true) }

        viewModelScope.launch {
            val translation = runCatching {
                translateTextUseCase(text, sourceLang.code, targetLang.code)
            }.getOrElse {
                sendEffect(
                    ConversationContract.Effect.ShowError(
                        it.message ?: "Translation failed"
                    )
                )
                updateState { copy(isTranslating = false) }
                resetListeningState()
                return@launch
            }

            val contentSrc: String
            val contentTarget: String
            when (side) {
                ConversationContract.Side.SRC -> {
                    contentSrc = text
                    contentTarget = translation
                }

                ConversationContract.Side.TARGET -> {
                    contentSrc = translation
                    contentTarget = text
                }
            }

            val newItem = ConversationItem(
                id = System.currentTimeMillis(),
                contentSrc = contentSrc,
                contentTarget = contentTarget,
                type = conversationType
            )

            updateState {
                copy(
                    messages = messages + newItem,
                    isTranslating = false,
                    partialText = "",
                    partialSide = null,
                    isListeningSrc = false,
                    isListeningTarget = false
                )
            }
        }
    }

    private fun applyLanguageSelection(language: LanguageItem) {
        val side = currentState.showLanguagePicker ?: return
        viewModelScope.launch {
            when (side) {
                ConversationContract.Side.SRC -> setSourceLanguageUseCase(language.code)
                ConversationContract.Side.TARGET -> setTargetLanguageUseCase(language.code)
            }
            updateState { copy(showLanguagePicker = null) }
        }
    }

    private fun swapLanguages() {
        viewModelScope.launch { swapLanguagesUseCase() }
    }

    private fun playMessage(item: ConversationItem, playSrc: Boolean) {
        ttsJob?.cancel()
        textToSpeechPort.stop()

        val text = if (playSrc) item.contentSrc else item.contentTarget
        if (text.isBlank()) return

        val locale = if (playSrc) {
            Locale.forLanguageTag(currentState.srcLanguage.locale)
        } else {
            Locale.forLanguageTag(currentState.targetLanguage.locale)
        }

        updateState { copy(isPlayingMessageId = item.id) }

        ttsJob = viewModelScope.launch {
            textToSpeechPort.speak(text, locale)
                .catch { throwable ->
                    updateState { copy(isPlayingMessageId = null) }
                    sendEffect(
                        ConversationContract.Effect.ShowError(
                            throwable.message ?: "Text-to-speech failed"
                        )
                    )
                }
                .collect { event ->
                    when (event) {
                        TtsEvent.Start -> Unit
                        TtsEvent.Done -> updateState { copy(isPlayingMessageId = null) }
                        is TtsEvent.Error -> {
                            updateState { copy(isPlayingMessageId = null) }
                            sendEffect(ConversationContract.Effect.ShowError(event.message))
                        }
                    }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        listeningJob?.cancel()
        ttsJob?.cancel()
        speechRecognizerPort.stop()
        textToSpeechPort.stop()
    }
}
