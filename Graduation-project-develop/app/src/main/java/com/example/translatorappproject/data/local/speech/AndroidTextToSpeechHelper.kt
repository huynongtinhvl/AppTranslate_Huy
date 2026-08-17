package com.example.translatorappproject.data.local.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.translatorappproject.domain.port.TextToSpeechPort
import com.example.translatorappproject.domain.port.TtsEvent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

class AndroidTextToSpeechHelper(
    private val appContext: Context
) : TextToSpeechPort {

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var initialized: Boolean = false

    private val initLock = Any()

    private suspend fun ensureInitialized(): Boolean {
        if (initialized && tts != null) return true

        return suspendCancellableCoroutine { cont ->
            // double-check trong lock, tránh tạo nhiều engine
            synchronized(initLock) {
                if (initialized && tts != null) {
                    if (cont.isActive) cont.resume(true)
                    return@suspendCancellableCoroutine
                }
                val engine = TextToSpeech(appContext) { status ->
                    val ok = status == TextToSpeech.SUCCESS
                    synchronized(initLock) { initialized = ok }
                    if (cont.isActive) cont.resume(ok)
                }
                tts = engine
                cont.invokeOnCancellation {
                    try {
                        engine.shutdown()
                    } catch (_: Throwable) {
                    }
                }
            }
        }
    }

    override fun speak(text: String, language: Locale): Flow<TtsEvent> = callbackFlow {
        val ready = ensureInitialized()
        val engine = tts
        if (!ready || engine == null) {
            trySend(TtsEvent.Error("TTS initialization failed"))
            close()
            return@callbackFlow
        }

        val langResult = engine.setLanguage(language)
        if (langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            trySend(TtsEvent.Error("Language not supported: ${language.toLanguageTag()}"))
            close()
            return@callbackFlow
        }

        val utteranceId = UUID.randomUUID().toString()

        val listener = object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                trySend(TtsEvent.Start)
            }

            override fun onDone(utteranceId: String?) {
                trySend(TtsEvent.Done)
                close()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                trySend(TtsEvent.Error("TTS error"))
                close()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                trySend(TtsEvent.Error("TTS error ($errorCode)"))
                close()
            }
        }
        engine.setOnUtteranceProgressListener(listener)

        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            trySend(TtsEvent.Error("TTS speak failed ($result)"))
            close()
        }

        awaitClose {
            // giữ engine sống, chỉ detach listener
            try {
                tts?.setOnUtteranceProgressListener(null)
            } catch (_: Throwable) {
            }
        }
    }

    override fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        initialized = false
    }
}
