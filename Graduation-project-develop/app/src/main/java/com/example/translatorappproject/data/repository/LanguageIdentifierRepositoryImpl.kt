package com.example.translatorappproject.data.repository

import com.example.translatorappproject.data.local.mlkit.MlKitLanguageIdDataSource
import com.example.translatorappproject.domain.repository.LanguageIdentifierRepository

class LanguageIdentifierRepositoryImpl(
    private val mlKitLanguageIdDataSource: MlKitLanguageIdDataSource
) : LanguageIdentifierRepository {

    override suspend fun identify(text: String): String =
        mlKitLanguageIdDataSource.identify(text)
}
