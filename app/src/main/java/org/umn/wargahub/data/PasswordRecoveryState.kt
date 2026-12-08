package org.umn.wargahub.data

sealed interface PasswordRecoveryState {
    data object Idle : PasswordRecoveryState

    data object Verifying : PasswordRecoveryState

    data class Ready(
        val userId: String
    ) : PasswordRecoveryState

    data class Failed(
        val message: String
    ) : PasswordRecoveryState

    data object Completed : PasswordRecoveryState
}