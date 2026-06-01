package com.sanariris.oidcauthsample.presentation

import dev.lokksmith.client.request.flow.AuthFlow.Initiation

internal actual suspend fun launchBrowserFlow(initiation: Initiation) {
    // Android では Compose の rememberAuthFlowLauncher が担うため no-op
}
