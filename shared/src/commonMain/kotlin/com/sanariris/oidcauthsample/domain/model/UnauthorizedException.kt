package com.sanariris.oidcauthsample.domain.model

/** サーバーが 401 Unauthorized を返したときにスローされるドメイン例外。 */
class UnauthorizedException(message: String = "401 Unauthorized") : Exception(message)
