package com.sanariris.oidcauthsample.presentation

import com.sanariris.oidcauthsample.domain.model.OidcTokens

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val tokens: OidcTokens) : AuthState()
    data class Error(val message: String) : AuthState()
}
