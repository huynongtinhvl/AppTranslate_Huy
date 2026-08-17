package com.example.translatorappproject.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.translatorappproject.domain.model.TranslateImageResult
import com.example.translatorappproject.domain.repository.TextRecognizerRepository
import com.example.translatorappproject.domain.repository.TextTranslateRepository
import com.example.translatorappproject.domain.repository.TranslateImageRepository
import com.example.translatorappproject.utils.ext.annotateWithTranslation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class TranslateImageRepositoryImpl(
    private val context: Context,
    private val textRecognizerRepository: TextRecognizerRepository,
    private val textTranslateRepository: TextTranslateRepository
) : TranslateImageRepository {

    override suspend fun translateImage(
        bitmap: Bitmap,
        targetLanguage: String
    ): TranslateImageResult = coroutineScope {
        val blocks = textRecognizerRepository.recognize(bitmap, languageHint = null)
        val concatText = blocks.joinToString(separator = "\n") { it.text }

        if (blocks.isEmpty() || concatText.isBlank()) {
            return@coroutineScope TranslateImageResult(
                annotatedBitmap = bitmap,
                recognizedText = concatText,
                translatedText = ""
            )
        }

        // translate song song từng block
        val translatedBlocks = blocks.map { block ->
            async {
                runCatching {
                    textTranslateRepository.translate(
                        text = block.text,
                        srcCode = "auto",
                        targetCode = targetLanguage
                    )
                }.getOrElse { block.text }
            }
        }.awaitAll()

        val translatedConcat = translatedBlocks.joinToString(separator = "\n")

        val annotatedBitmap = withContext(Dispatchers.Default) {
            bitmap.annotateWithTranslation(blocks, translatedBlocks)
        }

        TranslateImageResult(
            annotatedBitmap = annotatedBitmap,
            recognizedText = concatText,
            translatedText = translatedConcat
        )
    }
}
