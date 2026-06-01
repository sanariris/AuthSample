package com.sanariris.oidcauthsample.presentation

import dev.lokksmith.SingletonLokksmithProvider.lokksmith
import dev.lokksmith.client.request.flow.AuthFlow.Initiation
import dev.lokksmith.ios.launchAuthFlow

internal actual suspend fun launchBrowserFlow(initiation: Initiation) {
    lokksmith.launchAuthFlow(initiation)
}
