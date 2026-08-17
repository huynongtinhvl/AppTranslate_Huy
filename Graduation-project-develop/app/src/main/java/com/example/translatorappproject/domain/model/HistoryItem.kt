package com.example.translatorappproject.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class HistoryItem(
    val id: Long = 0,
    val inputText: String,
    val outputText: String,
    val srcLanguage: String,
    val targetLanguage: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
) : Parcelable
