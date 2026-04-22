package com.sanariris.oidcauthsample.presentation

import com.sanariris.oidcauthsample.domain.model.OidcConfig
import com.sanariris.oidcauthsample.domain.model.OidcDiscoveryDocument
import com.sanariris.oidcauthsample.domain.repository.OidcRepository
import com.sanariris.oidcauthsample.domain.usecase.BuildAuthUrlUseCase
import com.sanariris.oidcauthsample.domain.usecase.ExchangeCodeUseCase
import com.sanariris.oidcauthsample.domain.usecase.ExecuteWithTokenUseCase
import com.sanariris.oidcauthsample.domain.usecase.RefreshTokenUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OidcViewModel(
    private val repository: OidcRepository,
    private val browserLauncher: BrowserLauncher,
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val buildAuthUrl = BuildAuthUrlUseCase(repository)
    private val exchangeCode = ExchangeCodeUseCase(repository)
    private val refreshToken = RefreshTokenUseCase(repository)
    private val executeWithToken = ExecuteWithTokenUseCase(repository, refreshToken)

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    /** 保護されたアクションの実行結果。 */
    private val _actionState = MutableStateFlow<ActionState>(ActionState.Idle)
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()

    /** ログイン時の設定・Discovery を保持（リフレッシュ時に再利用）。 */
    private var currentConfig: OidcConfig? = null
    private var currentDiscovery: OidcDiscoveryDocument? = null

    fun startLogin(config: OidcConfig) {
        currentConfig = config
        scope.launch {
            _state.value = AuthState.Loading
            runCatching {
                val (url, pkceParams, discovery) = buildAuthUrl(config)
                currentDiscovery = discovery

                val authCode = browserLauncher.launch(url, config.redirectUri)

                exchangeCode(
                    tokenEndpoint = discovery.tokenEndpoint,
                    authCode = authCode,
                    config = config,
                    pkceParams = pkceParams,
                )
            }.fold(
                onSuccess = { tokens -> _state.value = AuthState.Success(tokens) },
                onFailure = { e -> _state.value = AuthState.Error(e.message ?: "Unknown error") },
            )
        }
    }

    /**
     * 保護されたアクションを実行する。
     * - トークンが有効なら即実行
     * - 期限切れならリフレッシュ後にリトライ
     * - リフレッシュ成功後は AuthState を新しいトークンで更新する
     */
    fun executeProtectedAction() {
        val config = currentConfig ?: run {
            _actionState.value = ActionState.Error("設定が見つかりません。再ログインしてください。")
            return
        }
        scope.launch {
            _actionState.value = ActionState.Running

            // Discovery は未キャッシュの場合（プロセス再起動後など）に再取得する
            val discovery = runCatching { repository.discover(config.issuer) }.getOrNull()
                ?: run {
                    _actionState.value = ActionState.Error("サーバー情報の取得に失敗しました。")
                    return@launch
                }
            currentDiscovery = discovery

            runCatching {
                executeWithToken(
                    config = config,
                    tokenEndpoint = discovery.tokenEndpoint,
                ) { accessToken ->
                    // userinfo エンドポイントへの実際の HTTP リクエスト。
                    // 401 が返ると HttpCallValidator が UnauthorizedException を投げ、
                    // ExecuteWithTokenUseCase がリフレッシュ→リトライを行う。
                    repository.getUserInfo(discovery.userinfoEndpoint, accessToken)
                }
            }.fold(
                onSuccess = { result ->
                    // リフレッシュが発生した場合も含め、最新トークンで画面を更新する
                    repository.loadTokens()?.let { _state.value = AuthState.Success(it) }
                    _actionState.value = ActionState.Success(result)
                },
                onFailure = { e ->
                    _actionState.value = ActionState.Error(e.message ?: "Unknown error")
                },
            )
        }
    }

    fun resetActionState() {
        _actionState.value = ActionState.Idle
    }

    fun logout() {
        scope.launch {
            repository.clearTokens()
            currentConfig = null
            currentDiscovery = null
            _state.value = AuthState.Idle
            _actionState.value = ActionState.Idle
        }
    }

    fun dispose() = scope.cancel()
}

sealed class ActionState {
    object Idle : ActionState()
    object Running : ActionState()
    data class Success(val message: String) : ActionState()
    data class Error(val message: String) : ActionState()
}
