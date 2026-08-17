package com.example.translatorappproject.data.source

import com.example.translatorappproject.domain.model.LanguageItem

object LanguageData {
    val LANGUAGE_LIST: List<LanguageItem> = listOf(
        LanguageItem("vi", "Vietnamese", "vi-VN"),
        LanguageItem("en", "English", "en-US"),
        LanguageItem("es", "Spanish", "es-ES"),
        LanguageItem("fr", "French", "fr-FR"),
        LanguageItem("de", "German", "de-DE"),
        LanguageItem("it", "Italian", "it-IT"),
        LanguageItem("pt", "Portuguese", "pt-PT"),
        LanguageItem("ru", "Russian", "ru-RU"),
        LanguageItem("ja", "Japanese", "ja-JP"),
        LanguageItem("ko", "Korean", "ko-KR"),
        LanguageItem("zh", "Chinese", "zh-CN"),
        LanguageItem("ar", "Arabic", "ar-SA"),
        LanguageItem("hi", "Hindi", "hi-IN"),
        LanguageItem("th", "Thai", "th-TH"),
        LanguageItem("tr", "Turkish", "tr-TR"),
        LanguageItem("nl", "Dutch", "nl-NL"),
        LanguageItem("pl", "Polish", "pl-PL"),
        LanguageItem("sv", "Swedish", "sv-SE"),
        LanguageItem("id", "Indonesian", "id-ID"),
        LanguageItem("ms", "Malay", "ms-MY"),
        LanguageItem("fil", "Filipino", "fil-PH"),
        LanguageItem("af", "Afrikaans", "af-ZA"),
        LanguageItem("bn", "Bengali", "bn-BD"),
        LanguageItem("mr", "Marathi", "mr-IN"),
        LanguageItem("uk", "Ukrainian", "uk-UA"),
        LanguageItem("ro", "Romanian", "ro-RO"),
        LanguageItem("cs", "Czech", "cs-CZ"),
        LanguageItem("hu", "Hungarian", "hu-HU"),
        LanguageItem("el", "Greek", "el-GR"),
        LanguageItem("he", "Hebrew", "he-IL"),
        LanguageItem("fa", "Persian", "fa-IR"),
        LanguageItem("ur", "Urdu", "ur-PK"),
        LanguageItem("ta", "Tamil", "ta-IN"),
        LanguageItem("te", "Telugu", "te-IN"),
        LanguageItem("sw", "Swahili", "sw-KE"),
        LanguageItem("am", "Amharic", "am-ET"),
        LanguageItem("zu", "Zulu", "zu-ZA"),
        LanguageItem("da", "Danish", "da-DK"),
        LanguageItem("no", "Norwegian", "no-NO"),
        LanguageItem("fi", "Finnish", "fi-FI"),
        LanguageItem("sk", "Slovak", "sk-SK"),
        LanguageItem("bg", "Bulgarian", "bg-BG"),
        LanguageItem("hr", "Croatian", "hr-HR"),
        LanguageItem("sr", "Serbian", "sr-RS"),
        LanguageItem("ca", "Catalan", "ca-ES"),
        LanguageItem("gl", "Galician", "gl-ES"),
        LanguageItem("eu", "Basque", "eu-ES"),
        LanguageItem("lt", "Lithuanian", "lt-LT"),
        LanguageItem("lv", "Latvian", "lv-LV"),
        LanguageItem("et", "Estonian", "et-EE"),
        LanguageItem("sl", "Slovenian", "sl-SI")
    )

    val LANGUAGE_DEFAULT_SRC = LANGUAGE_LIST.first { it.code == "vi" }
    val LANGUAGE_DEFAULT_TARGET = LANGUAGE_LIST.first { it.code == "en" }

    fun byCode(code: String): LanguageItem? = LANGUAGE_LIST.firstOrNull { it.code == code }
    fun byDisplayName(name: String): LanguageItem? =
        LANGUAGE_LIST.firstOrNull { it.displayName.equals(name, ignoreCase = true) }
}
