package com.example.translatorappproject.data.api

import com.example.translatorappproject.data.dto.GoogleTranslateResponseParser
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText

class GoogleTranslateService(private val client: HttpClient) {

    suspend fun translate(text: String, srcCode: String, targetCode: String): String {
        val response: HttpResponse = client.get("https://translate.googleapis.com/translate_a/single") {
            parameter("client", "gtx")
            parameter("sl", srcCode)
            parameter("tl", targetCode)
            parameter("dt", "t")
            parameter("q", text)
        }
        return GoogleTranslateResponseParser.parse(response.bodyAsText())
    }
}
