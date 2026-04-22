package com.sanariris.oidcauthsample.domain.model

data class OidcDiscoveryDocument(
    val issuer: String,
    val authorizationEndpoint: String,
    val tokenEndpoint: String,
    val userinfoEndpoint: String,
)
