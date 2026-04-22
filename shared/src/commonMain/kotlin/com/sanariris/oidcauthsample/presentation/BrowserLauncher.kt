package com.sanariris.oidcauthsample.presentation

/**
 * Abstraction for opening an external browser and receiving the OAuth redirect callback.
 * Android: Custom Tabs + callback Activity
 * iOS:     ASWebAuthenticationSession
 */
interface BrowserLauncher {
    /** Opens [url] in an external browser and suspends until the redirect to [redirectUri] arrives.
     *  Returns the raw authorization code from the callback query parameter. */
    suspend fun launch(url: String, redirectUri: String): String
}
