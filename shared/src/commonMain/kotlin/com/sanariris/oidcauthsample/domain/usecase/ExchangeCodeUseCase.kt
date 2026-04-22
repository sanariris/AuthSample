package com.sanariris.oidcauthsample.domain.usecase

import com.sanariris.oidcauthsample.domain.model.OidcConfig
import com.sanariris.oidcauthsample.domain.model.OidcTokens
import com.sanariris.oidcauthsample.domain.model.PkceParams
import com.sanariris.oidcauthsample.domain.repository.OidcRepository
import com.sanariris.oidcauthsample.util.IdTokenValidator

class ExchangeCodeUseCase(private val repository: OidcRepository) {

    suspend operator fun invoke(
        tokenEndpoint: String,
        authCode: String,
        config: OidcConfig,
        pkceParams: PkceParams,
    ): OidcTokens {
        val tokens = repository.exchangeCode(
            tokenEndpoint = tokenEndpoint,
            code = authCode,
            clientId = config.clientId,
            redirectUri = config.redirectUri,
            codeVerifier = pkceParams.verifier,
        )

        IdTokenValidator.validate(
            idToken = tokens.idToken,
            expectedNonce = pkceParams.nonce,
        )

        repository.saveTokens(tokens)
        return tokens
    }
}
