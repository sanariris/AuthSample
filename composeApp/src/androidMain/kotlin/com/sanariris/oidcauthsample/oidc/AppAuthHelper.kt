package com.sanariris.oidcauthsample.oidc

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.sanariris.oidcauthsample.domain.model.OidcConfig
import com.sanariris.oidcauthsample.domain.model.OidcTokens
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class AppAuthHelper(context: Context) {

    private val authService = AuthorizationService(context)

    suspend fun buildAuthIntent(config: OidcConfig): Intent {
        val serviceConfig = suspendCoroutine { cont ->
            AuthorizationServiceConfiguration.fetchFromIssuer(Uri.parse(config.issuer)) { conf, ex ->
                if (conf != null) cont.resume(conf)
                else cont.resumeWithException(ex ?: Exception("Discovery document fetch failed"))
            }
        }

        val requestBuilder = AuthorizationRequest.Builder(
            serviceConfig,
            config.clientId,
            ResponseTypeValues.CODE,
            Uri.parse(config.redirectUri),
        ).setScopes(config.scopes)

        config.audience?.let { audience ->
            requestBuilder.setAdditionalParameters(mapOf("audience" to audience))
        }

        return authService.getAuthorizationRequestIntent(requestBuilder.build())
    }

    suspend fun exchangeCode(response: AuthorizationResponse): OidcTokens {
        val tokenResponse = suspendCoroutine { cont ->
            authService.performTokenRequest(response.createTokenExchangeRequest()) { resp, ex ->
                if (resp != null) cont.resume(resp)
                else cont.resumeWithException(ex ?: Exception("Token exchange failed"))
            }
        }
        return OidcTokens(
            accessToken = tokenResponse.accessToken ?: error("No access token in response"),
            idToken = tokenResponse.idToken ?: "",
            refreshToken = tokenResponse.refreshToken,
            expiresAt = tokenResponse.accessTokenExpirationTime?.let { it / 1000L },
        )
    }

    fun dispose() = authService.dispose()
}
