package com.sanariris.oidcauthsample

import com.sanariris.oidcauthsample.data.remote.OidcDiscoveryService
import com.sanariris.oidcauthsample.data.remote.OidcTokenService
import com.sanariris.oidcauthsample.data.remote.OidcUserInfoService
import com.sanariris.oidcauthsample.data.repository.OidcRepositoryImpl
import com.sanariris.oidcauthsample.platform.TokenStorage
import com.sanariris.oidcauthsample.platform.createHttpClient
import com.sanariris.oidcauthsample.presentation.BrowserLauncher
import com.sanariris.oidcauthsample.presentation.OidcViewModel

/** Creates a fully wired [OidcViewModel]. Call this from platform-specific entry points. */
fun createOidcViewModel(
    tokenStorage: TokenStorage,
    browserLauncher: BrowserLauncher,
): OidcViewModel {
    val client = createHttpClient()
    val repository = OidcRepositoryImpl(
        discoveryService = OidcDiscoveryService(client),
        tokenService = OidcTokenService(client),
        userInfoService = OidcUserInfoService(client),
        tokenStorage = tokenStorage,
    )
    return OidcViewModel(repository = repository, browserLauncher = browserLauncher)
}
