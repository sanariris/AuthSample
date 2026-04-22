package com.sanariris.oidcauthsample.domain.model

/** RFC 7636 PKCE parameters + OIDC nonce, generated once per auth session. */
data class PkceParams(
    val verifier: String,
    val challenge: String,
    val nonce: String,
)
