package com.sanariris.oidcauthsample.platform

import com.sanariris.oidcauthsample.domain.model.PkceParams
import com.sanariris.oidcauthsample.util.toBase64Url

/** Generates RFC 7636 compliant PKCE parameters using platform crypto primitives. */
object PkceGenerator {

    fun generate(): PkceParams {
        // 32 random bytes → 43-char base64url verifier (within RFC 7636's 43–128 range)
        val verifier = generateRandomBytes(32).toBase64Url()
        // S256: SHA-256(verifier) base64url-encoded without padding
        val challenge = sha256(verifier.encodeToByteArray()).toBase64Url()
        val nonce = generateRandomBytes(16).toBase64Url()
        return PkceParams(verifier = verifier, challenge = challenge, nonce = nonce)
    }
}
