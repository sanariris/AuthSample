package com.sanariris.oidcauthsample

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform