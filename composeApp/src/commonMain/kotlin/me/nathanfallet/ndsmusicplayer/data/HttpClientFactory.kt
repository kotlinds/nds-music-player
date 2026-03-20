package me.nathanfallet.ndsmusicplayer.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createHttpClient() = HttpClient {
    install(ContentNegotiation) {
        val json = Json { ignoreUnknownKeys = true }
        json(json)
        // GitHub raw serves .json files as text/plain
        json(json, contentType = ContentType.Text.Plain)
    }
}
