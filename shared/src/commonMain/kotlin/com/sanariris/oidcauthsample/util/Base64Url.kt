package com.sanariris.oidcauthsample.util

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
fun ByteArray.toBase64Url(): String =
    Base64.encode(this)
        .replace('+', '-')
        .replace('/', '_')
        .trimEnd('=')

@OptIn(ExperimentalEncodingApi::class)
fun base64UrlDecode(input: String): ByteArray {
    val normalized = input.replace('-', '+').replace('_', '/')
    val padding = (4 - normalized.length % 4) % 4
    return Base64.decode(normalized + "=".repeat(padding))
}
