package org.umn.wargahub.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.wargahub.BuildConfig
import org.umn.wargahub.data.AuthRepository
import org.umn.wargahub.data.PasswordRecoveryState
import kotlinx.coroutines.flow.update
import org.umn.wargahub.data.AuthState

data class PasswordResetFormState(
    val password: String = "",
    val confirmPassword: String = "",
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class PasswordRecoveryViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _recoveryState =
        MutableStateFlow<PasswordRecoveryState>(
            PasswordRecoveryState.Idle
        )

    val recoveryState = _recoveryState.asStateFlow()

    private val _formState = MutableStateFlow(PasswordResetFormState())
    val formState = _formState.asStateFlow()

    private var saveJob: Job? = null

    private var verificationJob: Job? = null
    private var lastHandledCode: String? = null

    init {
        viewModelScope.launch {
            repository.observeAuthState().collect { session ->
                val recovery = _recoveryState.value
                        as? PasswordRecoveryState.Ready
                    ?: return@collect

                val activeUserId = (session as? AuthState.SignedIn)?.userId

                if (activeUserId != recovery.userId) {
                    saveJob?.cancel()

                    updateState(
                        PasswordRecoveryState.Failed(
                            "Sesi pemulihan sudah berubah. " +
                                    "Minta tautan pemulihan baru."
                        )
                    )
                }
            }
        }
    }

    fun handleCallback(
        code: String?,
        error: String?
    ) {
        // Hindari pertukaran kode yang sama saat Activity dibuat ulang.
        if (!code.isNullOrBlank() && code == lastHandledCode) return

        verificationJob?.cancel()
        saveJob?.cancel()

        if (!error.isNullOrBlank() || code.isNullOrBlank()) {
            updateState(
                PasswordRecoveryState.Failed(
                    "Link pemulihan tidak valid atau sudah kedaluwarsa. " +
                            "Minta link baru."
                )
            )
            return
        }

        lastHandledCode = code
        updateState(PasswordRecoveryState.Verifying)

        verificationJob = viewModelScope.launch {
            try {
                val userId = repository.verifyPasswordRecovery(code)

                updateState(
                    PasswordRecoveryState.Ready(userId)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                updateState(
                    PasswordRecoveryState.Failed(
                        "Link belum berhasil diverifikasi. " +
                                "Periksa koneksi dan minta link baru jika diperlukan."
                    )
                )
            }
        }
    }

    private fun updateState(state: PasswordRecoveryState) {

        if (state !is PasswordRecoveryState.Ready) {
            _formState.value = PasswordResetFormState()
        }

        _recoveryState.value = state

        if (BuildConfig.DEBUG) {
            Log.d(
                "WargaHubRecovery",
                "Status pemulihan: ${state.javaClass.simpleName}"
            )
        }
    }

    fun updatePassword(value: String) {
        if (_recoveryState.value !is PasswordRecoveryState.Ready) return
        if (_formState.value.isSaving) return

        _formState.update {
            it.copy(
                password = value,
                passwordError = null,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun updateConfirmPassword(value: String) {
        if (_recoveryState.value !is PasswordRecoveryState.Ready) return
        if (_formState.value.isSaving) return

        _formState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun savePassword() {
        val recovery = _recoveryState.value as? PasswordRecoveryState.Ready
            ?: return

        val input = _formState.value
        if (input.isSaving) return

        val passwordError = if (input.password.isEmpty()) {
            "Password baru tidak boleh kosong"
        } else {
            null
        }

        val confirmationError = when {
            input.confirmPassword.isEmpty() ->
                "Konfirmasi password tidak boleh kosong"
            input.confirmPassword != input.password ->
                "Konfirmasi password tidak sama"
            else -> null
        }

        _formState.update {
            it.copy(
                passwordError = passwordError,
                confirmPasswordError = confirmationError,
                errorMessage = null
            )
        }

        if (passwordError != null || confirmationError != null) return

        _formState.update { it.copy(isSaving = true) }

        saveJob = viewModelScope.launch {
            try {
                repository.updateRecoveredPassword(
                    expectedUserId = recovery.userId,
                    newPassword = input.password
                )

                updateState(PasswordRecoveryState.Completed)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _formState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage =
                            "Gagal menyimpan password. Periksa koneksi, " +
                                    "ketentuan password, dan validitas sesi."
                    )
                }
            }
        }
    }

    fun dismissRecovery() {
        if (_formState.value.isSaving) return

        verificationJob?.cancel()
        updateState(PasswordRecoveryState.Idle)
    }
}