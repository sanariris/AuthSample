package com.sanariris.oidcauthsample.util

/** 残り時間を人間が読みやすい文字列に変換する。 */
fun Long.toRemainingLabel(): String = when {
    this <= 0L  -> "期限切れ"
    this < 60L  -> "${this}秒"
    this < 3600L -> "${this / 60}分${this % 60}秒"
    else        -> "${this / 3600}時間${(this % 3600) / 60}分"
}
