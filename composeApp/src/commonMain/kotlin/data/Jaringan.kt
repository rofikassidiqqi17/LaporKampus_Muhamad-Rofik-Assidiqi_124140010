package com.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Memasang ContentNegotiation JSON, batas waktu 10 detik, dan validasi status HTTP sukses. */
fun HttpClientConfig<*>.pasangKonfigurasiJaringan(ignoreUnknownKeys: Boolean = true) {
    install(ContentNegotiation) {
        json(Json { this.ignoreUnknownKeys = ignoreUnknownKeys })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
    }
    expectSuccess = true
}

/** Membuat satu instance HttpClient bersama untuk seluruh aplikasi. */
fun buatClient() = HttpClient {
    pasangKonfigurasiJaringan()
}
