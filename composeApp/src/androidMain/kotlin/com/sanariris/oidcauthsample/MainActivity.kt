package com.sanariris.oidcauthsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sanariris.oidcauthsample.presentation.OidcViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: OidcViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        viewModel = OidcViewModel(
            clientId = CLIENT_ID,
            discoveryUrl = "$ISSUER/.well-known/openid-configuration",
            redirectUri = REDIRECT_URI,
            additionalParameters = mapOf("audience" to AUDIENCE),
            userInfoEndpoint = "$ISSUER/userinfo",
        )
        viewModel.initialize()

        setContent {
            App(viewModel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.dispose()
    }
}
