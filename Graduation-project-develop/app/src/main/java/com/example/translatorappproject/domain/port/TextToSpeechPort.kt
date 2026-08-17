package com.example.translatorappproject.domain.port

import kotlinx.coroutines.flow.Flow
import java.util.Locale

interface TextToSpeechPort {
    fun speak(text: String, language: Locale): Flow<TtsEvent>
    fun stop()
}
