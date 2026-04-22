package com.sanariris.oidcauthsample.domain.usecase

import com.sanariris.oidcauthsample.domain.model.OidcTokens
import com.sanariris.oidcauthsample.domain.repository.OidcRepository

class RefreshTokenUseCase(private val repository: OidcRepository) {

    suspend operator fun invoke(
        tokenEndpoint: String,
        refreshToken: String,
        clientId: String,
    ): OidcTokens {
        val refreshed = repository.refreshToken(
            tokenEndpoint = tokenEndpoint,
            refreshToken = refreshToken,
            clientId = clientId,
        )
        // 新しいトークンを保存（expiresAt の計算も saveTokens 内で行われる）
        repository.saveTokens(refreshed)
        return refreshed
    }
}
