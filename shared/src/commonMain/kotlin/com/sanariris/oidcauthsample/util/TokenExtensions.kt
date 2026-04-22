package com.sanariris.oidcauthsample.util

import com.sanariris.oidcauthsample.domain.model.OidcTokens
import com.sanariris.oidcauthsample.platform.currentTimeSeconds

/** ネットワーク遅延・時刻ズレを考慮した有効期限バッファ（秒）。 */
private const val EXPIRY_BUFFER_SECONDS = 30L

/** アクセストークンが有効期限切れ（またはバッファ内）の場合 true を返す。 */
fun OidcTokens.isExpired(): Boolean {
    val expiresAt = this.expiresAt ?: return false
    return currentTimeSeconds() >= expiresAt - EXPIRY_BUFFER_SECONDS
}

/** 残り有効秒数（負値は期限切れを意味する）。 */
fun OidcTokens.remainingSeconds(): Long =
    (this.expiresAt ?: return Long.MIN_VALUE) - currentTimeSeconds()

/** 残り時間を人間が読みやすい文字列に変換する。 */
fun Long.toRemainingLabel(): String = when {
    this <= 0L  -> "期限切れ"
    this < 60L  -> "${this}秒"
    this < 3600L -> "${this / 60}分${this % 60}秒"
    else        -> "${this / 3600}時間${(this % 3600) / 60}分"
}
