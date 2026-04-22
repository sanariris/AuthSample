package com.sanariris.oidcauthsample.platform

import java.security.MessageDigest
import java.security.SecureRandom

actual fun generateRandomBytes(length: Int): ByteArray {
    val bytes = ByteArray(length)
    SecureRandom().nextBytes(bytes)
    return bytes
}

actual fun sha256(input: ByteArray): ByteArray =
    MessageDigest.getInstance("SHA-256").digest(input)

actual fun currentTimeSeconds(): Long = System.currentTimeMillis() / 1000L
