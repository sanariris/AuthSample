package com.sanariris.oidcauthsample.platform

import com.sanariris.oidcauthsample.domain.model.OidcTokens

/**
 * Secure token storage.
 * Android: EncryptedSharedPreferences (AES256-GCM)
 * iOS: Keychain Services
 */
expect class TokenStorage {
    suspend fun save(tokens: OidcTokens)
    suspend fun load(): OidcTokens?
    suspend fun clear()
}
