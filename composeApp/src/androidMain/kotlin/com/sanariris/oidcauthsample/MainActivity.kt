package com.sanariris.oidcauthsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sanariris.oidcauthsample.oidc.AndroidBrowserLauncher
import com.sanariris.oidcauthsample.platform.TokenStorage

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: com.sanariris.oidcauthsample.presentation.OidcViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val tokenStorage = TokenStorage(applicationContext)
        val browserLauncher = AndroidBrowserLauncher(this)
        viewModel = createOidcViewModel(tokenStorage, browserLauncher)

        setContent {
            App(viewModel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.dispose()
    }
}
