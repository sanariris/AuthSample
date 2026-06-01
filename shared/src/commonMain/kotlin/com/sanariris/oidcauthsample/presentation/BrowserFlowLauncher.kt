package com.sanariris.oidcauthsample.presentation

import dev.lokksmith.client.request.flow.AuthFlow.Initiation

/** Android: no-op (Compose の rememberAuthFlowLauncher が担う). iOS: lokksmith.launchAuthFlow() を呼ぶ。 */
internal expect suspend fun launchBrowserFlow(initiation: Initiation)
