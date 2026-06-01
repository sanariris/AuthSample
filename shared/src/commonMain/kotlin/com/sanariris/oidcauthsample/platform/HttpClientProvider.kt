package com.sanariris.oidcauthsample.platform

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
