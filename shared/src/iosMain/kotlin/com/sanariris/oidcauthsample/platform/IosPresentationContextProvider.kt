package com.sanariris.oidcauthsample.platform

import platform.AuthenticationServices.ASWebAuthenticationPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASWebAuthenticationSession
import platform.UIKit.UIWindow
import platform.darwin.NSObject

/** Provides the key UIWindow as the presentation anchor for ASWebAuthenticationSession. */
class IosPresentationContextProvider(
    private val window: UIWindow,
) : NSObject(), ASWebAuthenticationPresentationContextProvidingProtocol {

    override fun presentationAnchorForWebAuthenticationSession(
        session: ASWebAuthenticationSession,
    ): UIWindow = window
}
