package com.sanariris.oidcauthsample.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.Security.SecRandomCopyBytes
import platform.Security.kSecRandomDefault
import platform.posix.time

@OptIn(ExperimentalForeignApi::class)
actual fun generateRandomBytes(length: Int): ByteArray {
    val bytes = ByteArray(length)
    bytes.usePinned { pinned ->
        // Reinterpret CPointer<ByteVar> to CPointer<UByteVar> — same memory layout, just sign difference
        SecRandomCopyBytes(kSecRandomDefault, length.toULong(), pinned.addressOf(0).reinterpret<UByteVar>())
    }
    return bytes
}

@OptIn(ExperimentalForeignApi::class)
actual fun sha256(input: ByteArray): ByteArray {
    val result = ByteArray(CC_SHA256_DIGEST_LENGTH.toInt())
    input.usePinned { inputPin ->
        result.usePinned { resultPin ->
            CC_SHA256(inputPin.addressOf(0), input.size.toUInt(), resultPin.addressOf(0).reinterpret<UByteVar>())
        }
    }
    return result
}

/** POSIX time is the most direct way to get epoch seconds on Apple platforms. */
@OptIn(ExperimentalForeignApi::class)
actual fun currentTimeSeconds(): Long = time(null)
