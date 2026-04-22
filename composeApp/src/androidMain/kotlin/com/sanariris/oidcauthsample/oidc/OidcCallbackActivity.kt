package com.sanariris.oidcauthsample.oidc

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Transparent trampoline Activity that receives the OAuth redirect URI intent,
 * extracts the authorization code, and immediately finishes.
 *
 * Declared in AndroidManifest with an intent-filter for the redirect URI scheme.
 */
class OidcCallbackActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        finish()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
        finish()
    }

    private fun handleIntent(intent: Intent) {
        val uri = intent.data ?: run {
            OidcCallbackManager.cancel(Exception("Callback intent had no data URI"))
            return
        }
        val code = uri.getQueryParameter("code") ?: run {
            OidcCallbackManager.cancel(Exception("No 'code' parameter in redirect URI"))
            return
        }
        OidcCallbackManager.complete(code)
    }
}
