package com.sanariris.oidcauthsample.data.repository

import com.sanariris.oidcauthsample.data.remote.OidcDiscoveryService
import com.sanariris.oidcauthsample.data.remote.OidcTokenService
import com.sanariris.oidcauthsample.data.remote.OidcUserInfoService
import com.sanariris.oidcauthsample.domain.model.OidcDiscoveryDocument
import com.sanariris.oidcauthsample.domain.model.OidcTokens
import com.sanariris.oidcauthsample.domain.repository.OidcRepository
import com.sanariris.oidcauthsample.platform.TokenStorage
import com.sanariris.oidcauthsample.platform.currentTimeSeconds

class OidcRepositoryImpl(
    private val discoveryService: OidcDiscoveryService,
    private val tokenService: OidcTokenService,
    private val userInfoService: OidcUserInfoService,
    private val tokenStorage: TokenStorage,
) : OidcRepository {

    private var cachedDiscovery: OidcDiscoveryDocument? = null

    override suspend fun discover(issuer: String): OidcDiscoveryDocument =
        cachedDiscovery ?: discoveryService.fetch(issuer).also { cachedDiscovery = it }

    override suspend fun exchangeCode(
        tokenEndpoint: String,
        code: String,
        clientId: String,
        redirectUri: String,
        codeVerifier: String,
    ): OidcTokens = tokenService.exchangeCode(
        tokenEndpoint = tokenEndpoint,
        code = code,
        clientId = clientId,
        redirectUri = redirectUri,
        codeVerifier = codeVerifier,
    )

    override suspend fun refreshToken(
        tokenEndpoint: String,
        refreshToken: String,
        clientId: String,
    ): OidcTokens = tokenService.refreshToken(
        tokenEndpoint = tokenEndpoint,
        refreshToken = refreshToken,
        clientId = clientId,
    )

    override suspend fun getUserInfo(userinfoEndpoint: String, accessToken: String): String =
        userInfoService.fetch(userinfoEndpoint, accessToken)

    /** expiresIn から expiresAt（絶対 Unix 秒）を算出してから保存する。 */
    override suspend fun saveTokens(tokens: OidcTokens) {
        val withExpiry = tokens.copy(
            expiresAt = tokens.expiresAt
                ?: tokens.expiresIn?.let { currentTimeSeconds() + it }
        )
        tokenStorage.save(withExpiry)
    }

    override suspend fun loadTokens(): OidcTokens? = tokenStorage.load()

    override suspend fun clearTokens() = tokenStorage.clear()
}
