package com.sanariris.oidcauthsample.presentation

import dev.lokksmith.client.Client

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val tokens: Client.Tokens) : AuthState()
    data class Error(val message: String) : AuthState()
}
