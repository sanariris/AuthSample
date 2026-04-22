package com.sanariris.oidcauthsample.util

import com.sanariris.oidcauthsample.platform.currentTimeSeconds
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * Minimal ID token validation (structure, nonce, expiry).
 * Signature verification is not performed here — integrate a JWKS endpoint for production use.
 */
object IdTokenValidator {

    private val json = Json { ignoreUnknownKeys = true }

    fun validate(idToken: String, expectedNonce: String) {
        val parts = idToken.split(".")
        require(parts.size == 3) { "Invalid JWT: expected 3 parts, got ${parts.size}" }

        val payloadJson = base64UrlDecode(parts[1]).decodeToString()
        val claims = json.decodeFromString<JsonObject>(payloadJson)

        val nonce = claims["nonce"]?.jsonPrimitive?.content
        require(nonce == expectedNonce) {
            "ID token nonce mismatch: expected=$expectedNonce, got=$nonce"
        }

        val exp = claims["exp"]?.jsonPrimitive?.longOrNull
            ?: error("ID token missing 'exp' claim")
        require(exp > currentTimeSeconds()) { "ID token has expired" }
    }
}
