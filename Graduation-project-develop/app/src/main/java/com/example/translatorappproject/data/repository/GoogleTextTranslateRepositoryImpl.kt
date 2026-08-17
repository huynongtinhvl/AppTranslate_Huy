package com.example.translatorappproject.data.repository

import com.example.translatorappproject.data.api.GoogleTranslateService
import com.example.translatorappproject.data.util.LanguageCodeMapper
import com.example.translatorappproject.domain.repository.TextTranslateRepository

class GoogleTextTranslateRepositoryImpl(
    private val service: GoogleTranslateService,
    private val codeMapper: LanguageCodeMapper
) : TextTranslateRepository {

    override suspend fun translate(text: String, srcCode: String, targetCode: String): String {
        if (text.isBlank()) return ""
        val src = codeMapper.toCode(srcCode)
        val target = codeMapper.toCode(targetCode)
        return service.translate(text, src, target)
    }
}
