package com.example.translatorappproject.utils.ext

fun <T> MutableList<T>.safeRemoveLast() {
    if (size > 1) {
        removeAt(size - 1)
    }
}