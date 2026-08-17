package com.example.translatorappproject.data.local.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.translatorappproject.domain.port.SpeechEvent
import com.example.translatorappproject.domain.port.SpeechRecognizerPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.util.Locale

class AndroidSpeechRecognizerHelper(
    private val appContext: Context
) : SpeechRecognizerPort {

    @Volatile
    private var recognizer: SpeechRecognizer? = null

    override fun listen(locale: Locale, preferOffline: Boolean): Flow<SpeechEvent> = callbackFlow {
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Throwable) {
        }
        recognizer = null

        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            trySend(SpeechEvent.Error("Speech recognition not available"))
            close()
            return@callbackFlow
        }

        val sr = try {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        } catch (t: Throwable) {
            trySend(SpeechEvent.Error("Failed to create SpeechRecognizer: ${t.message}"))
            close()
            return@callbackFlow
        }

        if (sr == null) {
            trySend(SpeechEvent.Error("Failed to create SpeechRecognizer"))
            close()
            return@callbackFlow
        }

        recognizer = sr

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
            }
        }

        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onEndOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onPartialResults(partialResults: Bundle) {
                val list = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = list?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    trySend(SpeechEvent.Partial(text))
                }
            }

            override fun onResults(results: Bundle) {
                val list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = list?.firstOrNull().orEmpty()
                trySend(SpeechEvent.Final(text))
                close()
            }

            override fun onError(error: Int) {
                trySend(SpeechEvent.Error(humanReadableError(error)))
                close()
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }

        withContext(Dispatchers.Main) {
            try {
                sr.setRecognitionListener(listener)
                sr.startListening(intent)
            } catch (t: Throwable) {
                trySend(SpeechEvent.Error("Failed to start listening: ${t.message}"))
                close()
            }
        }

        awaitClose {
            try {
                sr.setRecognitionListener(null)
                sr.cancel()
                sr.destroy()
            } catch (_: Throwable) {
            }
            if (recognizer === sr) {
                recognizer = null
            }
        }
    }

    override fun stop() {
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Throwable) {
        }
        recognizer = null
    }

    private fun humanReadableError(code: Int): String = when (code) {
        1 -> "Network timeout"
        2 -> "Network error"
        3 -> "Audio error"
        4 -> "Server error"
        5 -> "Client error"
        6 -> "Speech timeout"
        7 -> "No match"
        8 -> "Recognizer busy"
        9 -> "Insufficient permissions"
        else -> "Unknown error ($code)"
    }
}
