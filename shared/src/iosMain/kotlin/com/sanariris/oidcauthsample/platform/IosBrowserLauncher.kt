package com.sanariris.oidcauthsample.platform

import com.sanariris.oidcauthsample.presentation.BrowserLauncher
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AuthenticationServices.ASWebAuthenticationSession
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * iOS implementation using ASWebAuthenticationSession.
 * Handles browser launch and redirect in a single call — no separate callback activity needed.
 */
class IosBrowserLauncher : BrowserLauncher {

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun launch(url: String, redirectUri: String): String =
        suspendCancellableCoroutine { continuation ->
            val nsUrl = NSURL(string = url)
                ?: run {
                    continuation.resumeWithException(IllegalArgumentException("Invalid URL: $url"))
                    return@suspendCancellableCoroutine
                }

            val callbackScheme = redirectUri.substringBefore("://")

            // Keep a strong reference to the context provider so ARC does not release it early
            var contextProvider: IosPresentationContextProvider? = findContextProvider()

            val session = ASWebAuthenticationSession(
                uRL = nsUrl,
                callbackURLScheme = callbackScheme,
                completionHandler = { callbackUrl: NSURL?, error: NSError? ->
                    contextProvider = null // allow release after callback
                    when {
                        error != null ->
                            continuation.resumeWithException(
                                Exception(error.localizedDescription)
                            )
                        callbackUrl == null ->
                            continuation.resumeWithException(
                                Exception("No callback URL received")
                            )
                        else -> {
                            val code = parseCode(callbackUrl.absoluteString ?: "")
                            if (code != null) {
                                continuation.resume(code)
                            } else {
                                continuation.resumeWithException(
                                    Exception("Authorization code not found in callback URL")
                                )
                            }
                        }
                    }
                }
            )

            session.prefersEphemeralWebBrowserSession = true
            contextProvider?.let { session.presentationContextProvider = it }
            session.start()

            continuation.invokeOnCancellation { session.cancel() }
        }

    private fun parseCode(callbackUrl: String): String? =
        callbackUrl.substringAfter("?", "")
            .split("&")
            .firstOrNull { it.startsWith("code=") }
            ?.substringAfter("code=")
            ?.takeIf { it.isNotBlank() }

    @Suppress("DEPRECATION", "UNCHECKED_CAST")
    private fun findContextProvider(): IosPresentationContextProvider? {
        val window = (UIApplication.sharedApplication.windows as List<UIWindow>)
            .firstOrNull { it.isKeyWindow() }
        return window?.let { IosPresentationContextProvider(it) }
    }
}
