package com.example.translatorappproject.data.util

class LanguageCodeMapper {
    private val nameToCode = mapOf(
        "Vietnamese" to "vi",
        "English" to "en",
        "Spanish" to "es",
        "French" to "fr",
        "German" to "de",
        "Italian" to "it",
        "Portuguese" to "pt",
        "Russian" to "ru",
        "Japanese" to "ja",
        "Korean" to "ko",
        "Chinese" to "zh",
        "Arabic" to "ar",
        "Hindi" to "hi",
        "Thai" to "th",
        "Turkish" to "tr",
        "Dutch" to "nl",
        "Polish" to "pl",
        "Swedish" to "sv",
        "Indonesian" to "id",
        "Malay" to "ms",
        "Filipino" to "fil",
        "Afrikaans" to "af",
        "Bengali" to "bn",
        "Marathi" to "mr"
    )

    fun toCode(displayName: String): String {
        // nếu trông như ISO code rồi thì pass thẳng
        if (displayName.length in 2..3 && displayName.all { it.isLowerCase() }) return displayName
        return nameToCode[displayName] ?: "en"
    }
}
