package org.umn.wargahub.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import org.umn.wargahub.configs.supabase
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.umn.wargahub.configs.AUTH_REDIRECT_URL
import io.github.jan.supabase.auth.SignOutScope

class AuthRepository(
    private val client: SupabaseClient = supabase
) {

    fun observeAuthState(): Flow<AuthState> = flow {
        var lastKnownUserId: String? = null

        client.auth.sessionStatus.collect { status ->
            val state = when (status) {
                SessionStatus.Initializing -> {
                    AuthState.Initializing
                }

                is SessionStatus.NotAuthenticated -> {
                    lastKnownUserId = null
                    AuthState.SignedOut
                }

                is SessionStatus.Authenticated -> {
                    val userId = status.session.user?.id

                    if (userId != null) {
                        lastKnownUserId = userId
                        AuthState.SignedIn(userId)
                    } else {
                        AuthState.SessionUnavailable(lastKnownUserId)
                    }
                }

                is SessionStatus.RefreshFailure -> {
                    val userId = client.auth.currentUserOrNull()?.id
                        ?: lastKnownUserId

                    AuthState.SessionUnavailable(userId)
                }
            }

            emit(state)
        }
    }.distinctUntilChanged()

    fun currentUserIdOrNull(): String? =
        client.auth.currentUserOrNull()?.id

    suspend fun signUp(
        displayName: String,
        email: String,
        password: String
    ) {
        client.auth.signUpWith(
            provider = Email,
            redirectUrl = AUTH_REDIRECT_URL
        ) {
            this.email = email.trim()
            this.password = password

            data = buildJsonObject {
                put("display_name", displayName.trim())
            }
        }
    }

    suspend fun signIn(
        email: String,
        password: String
    ) {
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun signOut() {
        client.auth.signOut(scope = SignOutScope.LOCAL)
    }
}