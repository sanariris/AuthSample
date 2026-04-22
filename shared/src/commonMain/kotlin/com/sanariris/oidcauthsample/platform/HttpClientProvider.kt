package com.sanariris.oidcauthsample.platform

import com.sanariris.oidcauthsample.domain.model.UnauthorizedException
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpCallValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Creates a platform-specific Ktor HttpClient. */
expect fun createHttpClient(): HttpClient

/**
 * 全プラットフォームで共通の Ktor 設定。
 * - JSON シリアライザ
 * - 401 → [UnauthorizedException] への変換（ExecuteWithTokenUseCase のリトライ機構が捕捉する）
 */
fun HttpClientConfig<*>.applyCommonConfig() {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpCallValidator) {
        validateResponse { response ->
            if (response.status == HttpStatusCode.Unauthorized) {
                throw UnauthorizedException()
            }
        }
    }
}
