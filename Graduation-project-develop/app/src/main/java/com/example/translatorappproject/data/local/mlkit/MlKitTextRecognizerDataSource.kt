package com.example.translatorappproject.data.local.mlkit

import android.graphics.Bitmap
import android.graphics.Rect
import com.example.translatorappproject.domain.model.RecognizedTextBlock
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MlKitTextRecognizerDataSource {

    /**
     * Recognize text in [bitmap]. The [languageHint] selects which on-device script
     * recognizer model to use:
     *   - "zh" -> Chinese
     *   - "ja" -> Japanese
     *   - "ko" -> Korean
     *   - "hi" -> Devanagari
     *   - anything else / null -> Latin (default)
     */
    suspend fun recognize(
        bitmap: Bitmap,
        languageHint: String?
    ): List<RecognizedTextBlock> = suspendCancellableCoroutine { continuation ->
        val options = when (languageHint?.lowercase()) {
            "zh" -> ChineseTextRecognizerOptions.Builder().build()
            "ja" -> JapaneseTextRecognizerOptions.Builder().build()
            "ko" -> KoreanTextRecognizerOptions.Builder().build()
            "hi" -> DevanagariTextRecognizerOptions.Builder().build()
            else -> null
        }

        val recognizer = if (options != null) {
            TextRecognition.getClient(options)
        } else {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        }

        val image = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(image)
            .addOnSuccessListener { result ->
                val blocks = mutableListOf<RecognizedTextBlock>()
                for (block in result.textBlocks) {
                    val box = block.boundingBox ?: continue
                    val text = block.text
                    if (text.isNotBlank()) {
                        blocks += RecognizedTextBlock(
                            text = text,
                            boundingBox = Rect(box)
                        )
                    }
                }
                continuation.resume(blocks)
            }
            .addOnFailureListener { error ->
                continuation.resumeWithException(error)
            }
    }
}
