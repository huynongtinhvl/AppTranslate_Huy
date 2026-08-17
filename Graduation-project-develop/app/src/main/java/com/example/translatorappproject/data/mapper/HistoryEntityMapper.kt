package com.example.translatorappproject.data.mapper

import com.example.translatorappproject.data.local.database.entity.HistoryEntity
import com.example.translatorappproject.domain.model.HistoryItem

fun HistoryEntity.toDomain(): HistoryItem = HistoryItem(
    id = id,
    inputText = inputText,
    outputText = outputText,
    srcLanguage = srcLanguage,
    targetLanguage = targetLanguage,
    timestamp = timestamp,
    isFavorite = isFavorite
)

fun HistoryItem.toEntity(): HistoryEntity = HistoryEntity(
    id = id,
    inputText = inputText,
    outputText = outputText,
    srcLanguage = srcLanguage,
    targetLanguage = targetLanguage,
    timestamp = timestamp,
    isFavorite = isFavorite
)
