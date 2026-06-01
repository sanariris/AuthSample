package com.sanariris.oidcauthsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sanariris.oidcauthsample.presentation.ActionState
import com.sanariris.oidcauthsample.presentation.AuthState
import com.sanariris.oidcauthsample.presentation.OidcViewModel
import com.sanariris.oidcauthsample.util.toRemainingLabel
import dev.lokksmith.compose.AuthFlowLauncher.PlatformOptions
import dev.lokksmith.compose.rememberAuthFlowLauncher
import kotlinx.coroutines.delay

// Auth0 設定
internal const val ISSUER = "https://dev-pjzwncm32ptyr71t.us.auth0.com"
internal const val CLIENT_ID = "sFH2FYFBUiBhm9BPnfzrf7WXijcadTOp"
internal const val REDIRECT_URI = "com.sanariris.oidcauthsample://callback"
internal const val AUDIENCE = "https://dev-pjzwncm32ptyr71t.us.auth0.com/api/v2/"

@Composable
fun App(viewModel: OidcViewModel) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val authState = viewModel.state.collectAsState().value
            val actionState = viewModel.actionState.collectAsState().value
            val initiation = viewModel.initiation.collectAsState().value

            val authFlowLauncher = rememberAuthFlowLauncher()

            // initiation が更新されたらブラウザを開き、即座にクリアする
            LaunchedEffect(initiation) {
                initiation?.let {
                    authFlowLauncher.launch(
                        initiation = it,
                        options = PlatformOptions(
                            android = PlatformOptions.Android(
                                method = PlatformOptions.Android.Method.AuthTab()
                            )
                        )
                    )
                    viewModel.confirmInitiationLaunched()
                }
            }

            OidcScreen(
                authState = authState,
                actionState = actionState,
                onLoginClick = { viewModel.startLogin() },
                onLogoutClick = { viewModel.logout() },
                onProtectedActionClick = { viewModel.executeProtectedAction() },
                onDismissActionResult = { viewModel.resetActionState() },
            )
        }
    }
}

@Composable
private fun OidcScreen(
    authState: AuthState,
    actionState: ActionState,
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onProtectedActionClick: () -> Unit,
    onDismissActionResult: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("OIDC Auth Sample", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(32.dp))

        when (authState) {
            is AuthState.Idle -> {
                Button(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Login with Auth0")
                }
            }

            is AuthState.Loading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("認証中…")
            }

            is AuthState.Success -> {
                Text(
                    text = "ログイン済み",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))

                TokenExpiryCard(expiresAt = authState.tokens.accessToken.expiresAt)

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onProtectedActionClick,
                    enabled = actionState !is ActionState.Running,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (actionState is ActionState.Running) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text("保護された API を呼び出す")
                    }
                }

                when (actionState) {
                    is ActionState.Success -> {
                        Spacer(Modifier.height(12.dp))
                        Card(
                            onClick = onDismissActionResult,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                        ) {
                            Text(
                                text = actionState.message,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    is ActionState.Error -> {
                        Spacer(Modifier.height(12.dp))
                        Card(
                            onClick = onDismissActionResult,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                        ) {
                            Text(
                                text = "エラー: ${actionState.message}",
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    else -> Unit
                }

                Spacer(Modifier.height(24.dp))
                OutlinedButton(onClick = onLogoutClick, modifier = Modifier.fillMaxWidth()) {
                    Text("ログアウト")
                }
            }

            is AuthState.Error -> {
                Text(
                    text = "エラー: ${authState.message}",
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
                    Text("再試行")
                }
            }
        }
    }
}

@Composable
private fun TokenExpiryCard(expiresAt: Long?) {
    var remainingSeconds by remember(expiresAt) {
        mutableLongStateOf((expiresAt ?: 0L) - System.currentTimeMillis() / 1000L)
    }

    LaunchedEffect(expiresAt) {
        while (true) {
            remainingSeconds = (expiresAt ?: 0L) - System.currentTimeMillis() / 1000L
            delay(1000L)
        }
    }

    val isExpired = remainingSeconds <= 0
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isExpired)
                MaterialTheme.colorScheme.errorContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "アクセストークン有効期限",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            if (expiresAt == null) {
                Text("情報なし", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(
                    text = remainingSeconds.toRemainingLabel(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isExpired) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
