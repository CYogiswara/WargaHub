package org.umn.wargahub.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.wargahub.data.AuthRepository
import android.util.Log
import io.github.jan.supabase.auth.exception.AuthRestException
import org.umn.wargahub.BuildConfig

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ForgotPasswordViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState = _uiState.asStateFlow()

    fun updateEmail(value: String) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    fun submit() {
        val input = _uiState.value
        if (input.isLoading) return

        val email = input.email.trim()
        val error = when {
            email.isBlank() -> "Email tidak boleh kosong"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                "Format email tidak valid"
            else -> null
        }

        _uiState.update {
            it.copy(
                emailError = error,
                successMessage = null,
                errorMessage = null
            )
        }

        if (error != null) return

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                repository.requestPasswordReset(email)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage =
                            "Jika email terdaftar, tautan pemulihan akan dikirim. " +
                                    "Periksa kotak masuk dan folder spam."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    val detail = if (e is AuthRestException) {
                        "code=${e.errorCode}; detail=${e.errorDescription}"
                    } else {
                        "${e.javaClass.simpleName}: ${e.message}"
                    }

                    Log.e("WargaHubRecovery", "Permintaan reset gagal: $detail")
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage =
                            "Tautan belum dapat diminta. Periksa koneksi " +
                                    "atau coba lagi beberapa saat."
                    )
                }
            }
        }
    }
}