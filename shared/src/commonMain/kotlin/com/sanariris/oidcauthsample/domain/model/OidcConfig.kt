package com.sanariris.oidcauthsample.domain.model

data class OidcConfig(
    val issuer: String,
    val clientId: String,
    val redirectUri: String,
    val scopes: List<String> = listOf("openid", "profile", "email"),
    /** Auth0 API Audience (任意)。設定すると authorization request に audience パラメータを付加する。 */
    val audience: String? = null,
)
