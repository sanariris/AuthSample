package com.sanariris.oidcauthsample.platform

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.sanariris.oidcauthsample.domain.model.OidcTokens

actual class TokenStorage(context: Context) {

    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "oidc_secure_tokens",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    actual suspend fun save(tokens: OidcTokens) {
        prefs.edit().apply {
            putString(KEY_ACCESS, tokens.accessToken)
            putString(KEY_ID, tokens.idToken)
            putString(KEY_REFRESH, tokens.refreshToken)
            tokens.expiresAt?.let { putLong(KEY_EXPIRES_AT, it) } ?: remove(KEY_EXPIRES_AT)
            apply()
        }
    }

    actual suspend fun load(): OidcTokens? {
        val access = prefs.getString(KEY_ACCESS, null) ?: return null
        val id = prefs.getString(KEY_ID, null) ?: return null
        return OidcTokens(
            accessToken = access,
            idToken = id,
            refreshToken = prefs.getString(KEY_REFRESH, null),
            expiresAt = if (prefs.contains(KEY_EXPIRES_AT)) prefs.getLong(KEY_EXPIRES_AT, 0L) else null,
        )
    }

    actual suspend fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_ACCESS = "access_token"
        const val KEY_ID = "id_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
