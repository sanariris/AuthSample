package com.sanariris.oidcauthsample.platform

/** Platform-specific cryptographically secure random bytes. */
expect fun generateRandomBytes(length: Int): ByteArray

/** Platform-specific SHA-256 hash. */
expect fun sha256(input: ByteArray): ByteArray

/** Platform-specific current Unix time in seconds. */
expect fun currentTimeSeconds(): Long
