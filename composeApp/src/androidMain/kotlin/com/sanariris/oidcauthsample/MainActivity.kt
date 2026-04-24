package com.sanariris.oidcauthsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sanariris.oidcauthsample.oidc.AppAuthHelper
import com.sanariris.oidcauthsample.platform.TokenStorage

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: com.sanariris.oidcauthsample.presentation.OidcViewModel
    private lateinit var appAuthHelper: AppAuthHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val tokenStorage = TokenStorage(applicationContext)
        appAuthHelper = AppAuthHelper(this)
        viewModel = createOidcViewModel(tokenStorage)

        setContent {
            App(viewModel, appAuthHelper)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.dispose()
        appAuthHelper.dispose()
    }
}
