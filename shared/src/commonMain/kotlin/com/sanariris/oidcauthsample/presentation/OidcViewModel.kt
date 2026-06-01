package com.sanariris.oidcauthsample.presentation

import com.sanariris.oidcauthsample.platform.createHttpClient
import dev.lokksmith.SingletonLokksmithProvider.lokksmith
import dev.lokksmith.client.Client
import dev.lokksmith.client.request.flow.AuthFlow.Initiation
import dev.lokksmith.client.request.flow.AuthFlowResultProvider.Result
import dev.lokksmith.client.request.flow.authFlowResult
import dev.lokksmith.client.request.flow.authorizationCode.AuthorizationCodeFlow
import dev.lokksmith.client.request.flow.confirmAuthFlowResultConsumed
import dev.lokksmith.client.request.parameter.Scope
import dev.lokksmith.discoveryUrl
import dev.lokksmith.id
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OidcViewModel(
    private val clientId: String,
    private val discoveryUrl: String,
    private val redirectUri: String,
    private val additionalParameters: Map<String, String> = emptyMap(),
    private val userInfoEndpoint: String,
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val httpClient = createHttpClient()

    private val client = MutableStateFlow<Client?>(null)
    private val _initiation = MutableStateFlow<Initiation?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _actionState = MutableStateFlow<ActionState>(ActionState.Idle)

    val initiation: StateFlow<Initiation?> = _initiation.asStateFlow()
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()

    val state: StateFlow<AuthState> = combine(
        _isLoading,
        _error,
        client.flatMapLatest { it?.tokens ?: flowOf(null) },
    ) { isLoading, error, tokens ->
        when {
            error != null -> AuthState.Error(error)
            isLoading -> AuthState.Loading
            tokens != null -> AuthState.Success(tokens)
            else -> AuthState.Idle
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = AuthState.Idle,
    )

    init {
        // authFlowResult を監視してローディング/エラー状態を更新する
        scope.launch {
            client
                .flatMapLatest { it?.authFlowResult ?: flowOf(null) }
                .filterNotNull()
                .collect { result ->
                    when (result) {
                        is Result.Processing -> _isLoading.value = true
                        is Result.Cancelled -> {
                            _isLoading.value = false
                            _error.value = "Authentication cancelled"
                        }
                        is Result.Error -> {
                            _isLoading.value = false
                            _error.value = result.message
                        }
                        is Result.Success -> _isLoading.value = false
                        Result.Undefined -> Unit
                    }
                    client.value?.confirmAuthFlowResultConsumed()
                }
        }
    }

    /** アプリ起動時に一度呼ぶ。永続化されたトークンがあれば自動復元される。 */
    fun initialize() {
        scope.launch {
            val c = lokksmith.getOrCreate(
                key = clientId,
            ) {
                id = clientId
                discoveryUrl = this@OidcViewModel.discoveryUrl
            }
            client.value = c
        }
    }

    fun startLogin() {
        val c = client.value ?: return
        val flow = c.authorizationCodeFlow(
            AuthorizationCodeFlow.Request(
                redirectUri = redirectUri,
                scope = setOf(Scope.Email, Scope.Profile),
                additionalParameters = additionalParameters,
            )
        )
        scope.launch {
            _isLoading.value = true
            _error.value = null
            val initiation = flow.prepare()
            _initiation.value = initiation      // Android Compose が観測してブラウザを開く
            launchBrowserFlow(initiation)        // iOS では ASWebAuthenticationSession を直接起動
        }
    }

    /** Compose 側でブラウザを起動した後に呼ぶ。 */
    fun confirmInitiationLaunched() {
        _initiation.value = null
    }

    fun executeProtectedAction() {
        val c = client.value ?: run {
            _actionState.value = ActionState.Error("未ログインです。再ログインしてください。")
            return
        }
        scope.launch {
            _actionState.value = ActionState.Running
            runCatching {
                var responseText = ""
                c.runWithTokens { tokens ->
                    responseText = httpClient.get(userInfoEndpoint) {
                        bearerAuth(tokens.accessToken.token)
                    }.bodyAsText()
                }
                responseText
            }.fold(
                onSuccess = { result -> _actionState.value = ActionState.Success(result) },
                onFailure = { e -> _actionState.value = ActionState.Error(e.message ?: "Unknown error") },
            )
        }
    }

    fun resetActionState() {
        _actionState.value = ActionState.Idle
    }

    fun clearError() {
        _error.value = null
    }

    fun logout() {
        scope.launch {
            client.value?.resetTokens()
            _actionState.value = ActionState.Idle
            _error.value = null
        }
    }

    fun dispose() {
        httpClient.close()
        scope.cancel()
    }
}

sealed class ActionState {
    object Idle : ActionState()
    object Running : ActionState()
    data class Success(val message: String) : ActionState()
    data class Error(val message: String) : ActionState()
}
