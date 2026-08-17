package com.example.translatorappproject.data.local.mlkit

import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class MlKitLanguageIdDataSource {

    private val languageIdentifier = LanguageIdentification.getClient(
        LanguageIdentificationOptions.Builder()
            .setConfidenceThreshold(0.3f)
            .build()
    )

    /**
     * Identify the language ISO code of the given text. Returns "und" when ML Kit
     * cannot determine the language with confidence above the configured threshold.
     */
    suspend fun identify(text: String): String =
        suspendCancellableCoroutine { continuation ->
            languageIdentifier.identifyLanguage(text)
                .addOnSuccessListener { language ->
                    continuation.resume(language ?: "und")
                }
                .addOnFailureListener {
                    continuation.resume("und")
                }
        }
}
