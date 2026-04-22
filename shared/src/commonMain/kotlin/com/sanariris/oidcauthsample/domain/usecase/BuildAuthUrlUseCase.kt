package com.sanariris.oidcauthsample.domain.usecase

import com.sanariris.oidcauthsample.domain.model.OidcConfig
import com.sanariris.oidcauthsample.domain.model.OidcDiscoveryDocument
import com.sanariris.oidcauthsample.domain.model.PkceParams
import com.sanariris.oidcauthsample.domain.repository.OidcRepository
import com.sanariris.oidcauthsample.platform.PkceGenerator

class BuildAuthUrlUseCase(private val repository: OidcRepository) {

    data class Result(
        val url: String,
        val pkceParams: PkceParams,
        val discoveryDocument: OidcDiscoveryDocument,
    )

    suspend operator fun invoke(config: OidcConfig): Result {
        val discovery = repository.discover(config.issuer)
        val pkceParams = PkceGenerator.generate()

        val url = buildString {
            append(discovery.authorizationEndpoint)
            append("?response_type=code")
            append("&client_id=${config.clientId.urlEncode()}")
            append("&redirect_uri=${config.redirectUri.urlEncode()}")
            append("&scope=${config.scopes.joinToString(" ").urlEncode()}")
            append("&code_challenge=${pkceParams.challenge}")
            append("&code_challenge_method=S256")
            append("&nonce=${pkceParams.nonce}")
            append("&state=${pkceParams.nonce}")
            // Auth0 の API Audience が指定された場合のみ付加する
            config.audience?.let { append("&audience=${it.urlEncode()}") }
        }

        return Result(url = url, pkceParams = pkceParams, discoveryDocument = discovery)
    }

    // Minimal percent-encoding for query parameter values
    private fun String.urlEncode(): String = this
        .replace("%", "%25")
        .replace(" ", "%20")
        .replace("+", "%2B")
        .replace(":", "%3A")
        .replace("/", "%2F")
        .replace("@", "%40")
        .replace("?", "%3F")
        .replace("#", "%23")
        .replace("&", "%26")
        .replace("=", "%3D")
}
