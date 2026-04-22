package com.sanariris.oidcauthsample.data.remote

import com.sanariris.oidcauthsample.data.remote.dto.TokenResponseDto
import com.sanariris.oidcauthsample.domain.model.OidcTokens
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.http.Parameters

class OidcTokenService(private val client: HttpClient) {

    suspend fun refreshToken(
        tokenEndpoint: String,
        refreshToken: String,
        clientId: String,
    ): OidcTokens {
        val dto: TokenResponseDto = client.submitForm(
            url = tokenEndpoint,
            formParameters = Parameters.build {
                append("grant_type", "refresh_token")
                append("refresh_token", refreshToken)
                append("client_id", clientId)
            }
        ).body()

        return OidcTokens(
            accessToken = dto.accessToken,
            idToken = dto.idToken,
            refreshToken = dto.refreshToken ?: refreshToken, // 新しい RT がなければ既存のものを保持
            tokenType = dto.tokenType,
            expiresIn = dto.expiresIn,
        )
    }

    suspend fun exchangeCode(
        tokenEndpoint: String,
        code: String,
        clientId: String,
        redirectUri: String,
        codeVerifier: String,
    ): OidcTokens {
        val dto: TokenResponseDto = client.submitForm(
            url = tokenEndpoint,
            formParameters = Parameters.build {
                append("grant_type", "authorization_code")
                append("code", code)
                append("client_id", clientId)
                append("redirect_uri", redirectUri)
                append("code_verifier", codeVerifier)
            }
        ).body()

        return OidcTokens(
            accessToken = dto.accessToken,
            idToken = dto.idToken,
            refreshToken = dto.refreshToken,
            tokenType = dto.tokenType,
            expiresIn = dto.expiresIn,
        )
    }
}
