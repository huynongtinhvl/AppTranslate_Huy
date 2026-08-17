package com.example.translatorappproject.domain.port

sealed interface TtsEvent {
    data object Start : TtsEvent
    data object Done : TtsEvent
    data class Error(val message: String) : TtsEvent
}
