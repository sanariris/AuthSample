package com.sanariris.oidcauthsample.oidc

import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.sanariris.oidcauthsample.presentation.BrowserLauncher
import kotlinx.coroutines.CompletableDeferred

/**
 * Android implementation of [BrowserLauncher] using Chrome Custom Tabs.
 *
 * Flow:
 * 1. Register a [CompletableDeferred] in [OidcCallbackManager].
 * 2. Open the authorization URL in a Custom Tab.
 * 3. Suspend until [OidcCallbackActivity] receives the redirect and completes the deferred.
 */
class AndroidBrowserLauncher(private val context: Context) : BrowserLauncher {

    override suspend fun launch(url: String, redirectUri: String): String {
        val deferred = CompletableDeferred<String>()
        OidcCallbackManager.pendingCallback = deferred

        CustomTabsIntent.Builder()
            .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
            .build()
            .launchUrl(context, Uri.parse(url))

        return try {
            deferred.await()
        } catch (e: Exception) {
            OidcCallbackManager.pendingCallback = null
            throw e
        }
    }
}
