package com.sanariris.oidcauthsample.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

/**
 * OIDC userinfo エンドポイントを呼び出すサービス。
 * Ktor の HttpCallValidator が 401 を UnauthorizedException に変換するため、
 * このサービス自体は認証エラーの検知ロジックを持たない。
 */
class OidcUserInfoService(private val client: HttpClient) {

    suspend fun fetch(userinfoEndpoint: String, accessToken: String): String =
        client.get(userinfoEndpoint) {
            bearerAuth(accessToken)
        }.bodyAsText()
}
