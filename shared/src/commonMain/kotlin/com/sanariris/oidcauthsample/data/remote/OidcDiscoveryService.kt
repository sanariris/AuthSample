package com.sanariris.oidcauthsample.data.remote

import com.sanariris.oidcauthsample.data.remote.dto.DiscoveryDto
import com.sanariris.oidcauthsample.domain.model.OidcDiscoveryDocument
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class OidcDiscoveryService(private val client: HttpClient) {

    suspend fun fetch(issuer: String): OidcDiscoveryDocument {
        val url = issuer.trimEnd('/') + "/.well-known/openid-configuration"
        val dto: DiscoveryDto = client.get(url).body()
        return OidcDiscoveryDocument(
            issuer = dto.issuer,
            authorizationEndpoint = dto.authorizationEndpoint,
            tokenEndpoint = dto.tokenEndpoint,
            userinfoEndpoint = dto.userinfoEndpoint,
        )
    }
}
