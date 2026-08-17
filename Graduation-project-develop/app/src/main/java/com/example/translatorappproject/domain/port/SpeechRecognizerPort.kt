package com.example.translatorappproject.domain.port

import kotlinx.coroutines.flow.Flow
import java.util.Locale

interface SpeechRecognizerPort {
    fun listen(locale: Locale, preferOffline: Boolean = false): Flow<SpeechEvent>
    fun stop()
}
