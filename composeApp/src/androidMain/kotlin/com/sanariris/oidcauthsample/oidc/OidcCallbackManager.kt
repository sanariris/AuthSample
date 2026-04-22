package com.sanariris.oidcauthsample.oidc

import kotlinx.coroutines.CompletableDeferred

/**
 * Process-level singleton that bridges OidcCallbackActivity → AndroidBrowserLauncher.
 * One deferred is live at a time (single concurrent login flow).
 */
object OidcCallbackManager {

    @Volatile
    var pendingCallback: CompletableDeferred<String>? = null

    fun complete(code: String) {
        pendingCallback?.complete(code)
        pendingCallback = null
    }

    fun cancel(cause: Throwable? = null) {
        pendingCallback?.cancel(
            kotlinx.coroutines.CancellationException("Login cancelled", cause)
        )
        pendingCallback = null
    }
}
