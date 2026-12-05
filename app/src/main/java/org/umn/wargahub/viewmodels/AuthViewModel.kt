package org.umn.wargahub.viewmodels

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.wargahub.BuildConfig
import org.umn.wargahub.data.AuthRepository
import org.umn.wargahub.data.AuthState

data class AuthFormUiState(
    val isRegistering: Boolean = false,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(AuthFormUiState())
    val formState: StateFlow<AuthFormUiState> = _formState.asStateFlow()

    val authState: StateFlow<AuthState> =
        repository.observeAuthState()
            .onEach { state ->
                if (BuildConfig.DEBUG) {
                    Log.d(
                        "WargaHubAuth",
                        "Status sesi: ${state.javaClass.simpleName}"
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = AuthState.Initializing
            )

    fun updateDisplayName(value: String) {
        if (_formState.value.isLoading) return

        _formState.update {
            it.copy(
                displayName = value,
                displayNameError = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    fun updateEmail(value: String) {
        if (_formState.value.isLoading) return

        _formState.update {
            it.copy(
                email = value,
                emailError = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    fun updatePassword(value: String) {
        if (_formState.value.isLoading) return

        _formState.update {
            it.copy(
                password = value,
                passwordError = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    fun setRegistering(isRegistering: Boolean) {
        val current = _formState.value
        if (current.isLoading || current.isRegistering == isRegistering) return

        _formState.value = AuthFormUiState(
            isRegistering = isRegistering,
            displayName = current.displayName,
            email = current.email
        )
    }

    fun submit() {
        val input = _formState.value
        if (input.isLoading) return

        val nameError =
            if (input.isRegistering && input.displayName.isBlank()) {
                "Nama tidak boleh kosong"
            } else {
                null
            }

        val emailError = when {
            input.email.isBlank() -> "Email tidak boleh kosong"
            !Patterns.EMAIL_ADDRESS.matcher(input.email.trim()).matches() ->
                "Format email tidak valid"
            else -> null
        }

        val passwordError =
            if (input.password.isEmpty()) "Password tidak boleh kosong"
            else null

        _formState.update {
            it.copy(
                displayNameError = nameError,
                emailError = emailError,
                passwordError = passwordError,
                successMessage = null,
                errorMessage = null
            )
        }

        if (nameError != null || emailError != null || passwordError != null) {
            return
        }

        _formState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                if (input.isRegistering) {
                    repository.signUp(
                        displayName = input.displayName,
                        email = input.email,
                        password = input.password
                    )

                    _formState.update {
                        it.copy(
                            password = "",
                            successMessage =
                                "Permintaan pendaftaran berhasil. " +
                                        "Periksa email untuk konfirmasi akun."
                        )
                    }
                } else {
                    repository.signIn(
                        email = input.email,
                        password = input.password
                    )

                    _formState.update {
                        it.copy(
                            password = "",
                            successMessage = "Berhasil masuk."
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _formState.update {
                    it.copy(
                        errorMessage = if (input.isRegistering) {
                            "Pendaftaran gagal. Periksa koneksi dan data " +
                                    "pendaftaran, termasuk ketentuan password."
                        } else {
                            "Gagal masuk. Periksa koneksi, email, password, " +
                                    "dan pastikan email sudah dikonfirmasi."
                        }
                    )
                }
            } finally {
                _formState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun signOut() {
        if (_formState.value.isLoading) return
        if (authState.value !is AuthState.SignedIn) return

        _formState.update {
            it.copy(
                isLoading = true,
                successMessage = null,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                repository.signOut()

                // Kosongkan input akun sebelumnya.
                _formState.value = AuthFormUiState(
                    isLoading = true,
                    successMessage = "Berhasil keluar dari akun."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _formState.update {
                    it.copy(
                        errorMessage =
                            "Gagal keluar dari akun. Periksa koneksi dan coba lagi."
                    )
                }
            } finally {
                _formState.update { it.copy(isLoading = false) }
            }
        }
    }
}