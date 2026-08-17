package com.example.translatorappproject.utils.ext

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun getCurrentFormattedTime(): String {
    val current = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    return current.format(formatter)
}