package com.example.translatorappproject.domain.model

enum class ConversationType { SRC, TARGET }

data class ConversationItem(
    val id: Long = 0,
    val contentSrc: String,
    val contentTarget: String,
    val type: ConversationType,
    val timestamp: Long = System.currentTimeMillis()
)
