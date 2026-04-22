package com.sanariris.oidcauthsample.domain.model

data class OidcTokens(
    val accessToken: String,
    val idToken: String,
    val refreshToken: String?,
    val tokenType: String = "Bearer",
    /** サーバーが返す有効期間（秒）。保存後は expiresAt を使う。 */
    val expiresIn: Long? = null,
    /** ローカルで計算した有効期限（Unix秒）。保存・復元される。 */
    val expiresAt: Long? = null,
)
