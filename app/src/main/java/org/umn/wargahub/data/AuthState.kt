package org.umn.wargahub.data

sealed interface AuthState {

    data object Initializing : AuthState

    data object SignedOut : AuthState

    data class SignedIn(
        val userId: String
    ) : AuthState

    data class SessionUnavailable(
        val userId: String?
    ) : AuthState
}