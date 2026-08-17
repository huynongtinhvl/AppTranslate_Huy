package com.example.translatorappproject.data.dto

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray

object GoogleTranslateResponseParser {
    fun parse(json: String): String {
        if (json.isBlank()) return ""
        return try {
            val root = Json.parseToJsonElement(json).jsonArray
            val sentences = root[0].jsonArray
            sentences.joinToString("") { sentence ->
                val translated = sentence.jsonArray[0]
                if (translated is JsonPrimitive) translated.content else ""
            }
        } catch (e: Exception) {
            ""
        }
    }
}
