package com.example.translatorappproject.utils.ext

fun String.isVideo(): Boolean =
    substringAfterLast('.', "").lowercase() in setOf(
        "mp4", "mkv", "mov", "webm"
    )

fun String.isImage(): Boolean =
    substringAfterLast('.', "").lowercase() in setOf(
        "jpg", "jpeg", "png", "webp", "gif"
    )