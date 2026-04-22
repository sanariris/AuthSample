package com.sanariris.oidcauthsample.domain.repository

import com.sanariris.oidcauthsample.domain.model.OidcDiscoveryDocument
import com.sanariris.oidcauthsample.domain.model.OidcTokens

interface OidcRepository {
    suspend fun discover(issuer: String): OidcDiscoveryDocument
    suspend fun exchangeCode(
        tokenEndpoint: String,
        code: String,
        clientId: String,
        redirectUri: String,
        codeVerifier: String,
    ): OidcTokens
    suspend fun refreshToken(
        tokenEndpoint: String,
        refreshToken: String,
        clientId: String,
    ): OidcTokens
    /** Bearer トークンを付けて userinfo エンドポイントを呼び出す。401 は UnauthorizedException になる。 */
    suspend fun getUserInfo(userinfoEndpoint: String, accessToken: String): String
    suspend fun saveTokens(tokens: OidcTokens)
    suspend fun loadTokens(): OidcTokens?
    suspend fun clearTokens()
}
