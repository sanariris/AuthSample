package com.sanariris.oidcauthsample.platform

import com.sanariris.oidcauthsample.domain.model.OidcTokens
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.NSData
import platform.Foundation.NSMutableDictionary
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.setObject
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)
@Suppress("CAST_NEVER_SUCCEEDS", "UNCHECKED_CAST")
actual class TokenStorage {

    private val service = "com.sanariris.oidcauthsample"

    actual suspend fun save(tokens: OidcTokens) {
        keychainWrite(KEY_ACCESS, tokens.accessToken)
        keychainWrite(KEY_ID, tokens.idToken)
        tokens.refreshToken?.let { keychainWrite(KEY_REFRESH, it) } ?: keychainDelete(KEY_REFRESH)
        tokens.expiresAt?.let { keychainWrite(KEY_EXPIRES_AT, it.toString()) } ?: keychainDelete(KEY_EXPIRES_AT)
    }

    actual suspend fun load(): OidcTokens? {
        val access = keychainRead(KEY_ACCESS) ?: return null
        val id = keychainRead(KEY_ID) ?: return null
        return OidcTokens(
            accessToken = access,
            idToken = id,
            refreshToken = keychainRead(KEY_REFRESH),
            expiresAt = keychainRead(KEY_EXPIRES_AT)?.toLongOrNull(),
        )
    }

    actual suspend fun clear() {
        keychainDelete(KEY_ACCESS)
        keychainDelete(KEY_ID)
        keychainDelete(KEY_REFRESH)
        keychainDelete(KEY_EXPIRES_AT)
    }

    private fun keychainWrite(key: String, value: String) {
        keychainDelete(key)
        val bytes = value.encodeToByteArray()
        val data = bytes.usePinned { pinned ->
            NSData.create(
                bytes = pinned.addressOf(0).reinterpret<UByteVar>(),
                length = bytes.size.toULong(),
            )
        } ?: return

        val query = baseQuery(key)
        query.setObject(data, forKey = kSecValueData as NSString)

        @Suppress("UNCHECKED_CAST")
        SecItemAdd(query as CFDictionaryRef, null)
    }

    private fun keychainRead(key: String): String? = memScoped {
        val query = baseQuery(key)
        query.setObject(kSecMatchLimitOne, forKey = kSecMatchLimit as NSString)
        query.setObject(kCFBooleanTrue!!, forKey = kSecReturnData as NSString)

        val resultRef = alloc<CFTypeRefVar>()
        @Suppress("UNCHECKED_CAST")
        val status = SecItemCopyMatching(query as CFDictionaryRef, resultRef.ptr)
        if (status != errSecSuccess) return@memScoped null

        val nsData = resultRef.value as? NSData ?: return@memScoped null
        nsDataToString(nsData)
    }

    private fun keychainDelete(key: String) {
        @Suppress("UNCHECKED_CAST")
        SecItemDelete(baseQuery(key) as CFDictionaryRef)
    }

    private fun baseQuery(key: String): NSMutableDictionary =
        NSMutableDictionary().apply {
            setObject(kSecClassGenericPassword!!, forKey = kSecClass as NSString)
            setObject(service as NSString, forKey = kSecAttrService as NSString)
            setObject(key as NSString, forKey = kSecAttrAccount as NSString)
        }

    private fun nsDataToString(data: NSData): String? {
        val length = data.length.toInt()
        if (length == 0) return null
        val bytes = ByteArray(length)
        bytes.usePinned { pinned ->
            memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
        return bytes.decodeToString()
    }

    private companion object {
        const val KEY_ACCESS = "access_token"
        const val KEY_ID = "id_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
