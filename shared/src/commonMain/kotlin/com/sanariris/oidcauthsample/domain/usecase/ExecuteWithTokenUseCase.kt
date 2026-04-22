package com.sanariris.oidcauthsample.domain.usecase

import com.sanariris.oidcauthsample.domain.model.OidcConfig
import com.sanariris.oidcauthsample.domain.model.UnauthorizedException
import com.sanariris.oidcauthsample.domain.repository.OidcRepository

/**
 * アクセストークンを渡してアクションを実行し、401 を受信したら自動リフレッシュ後にリトライするユースケース。
 *
 * フロー:
 *  1. 保存済みトークンを取得してアクションを実行
 *  2. [UnauthorizedException] (401) を受信 → リフレッシュトークンで更新
 *  3. 新しいアクセストークンでアクションを1回だけリトライ
 *
 * ※ Ktor の HttpCallValidator が 401 レスポンスを [UnauthorizedException] に変換する。
 */
class ExecuteWithTokenUseCase(
    private val repository: OidcRepository,
    private val refreshTokenUseCase: RefreshTokenUseCase,
) {
    suspend operator fun <T> invoke(
        config: OidcConfig,
        tokenEndpoint: String,
        action: suspend (accessToken: String) -> T,
    ): T {
        val tokens = repository.loadTokens()
            ?: error("未ログインです。先にログインしてください。")

        return try {
            // まずそのままトークンでアクションを試みる
            action(tokens.accessToken)
        } catch (_: UnauthorizedException) {
            // 401 受信 → リフレッシュして1回だけリトライ
            val refreshToken = tokens.refreshToken
                ?: throw IllegalStateException(
                    "401 を受信しましたがリフレッシュトークンがありません。再ログインしてください。"
                )

            val refreshed = refreshTokenUseCase(
                tokenEndpoint = tokenEndpoint,
                refreshToken = refreshToken,
                clientId = config.clientId,
            )

            // リフレッシュ後のリトライは例外をそのまま伝播させる（無限ループ防止）
            action(refreshed.accessToken)
        }
    }
}
