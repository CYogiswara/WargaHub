package org.umn.wargahub.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.wargahub.data.AccountReportsRepository
import org.umn.wargahub.data.AccountReportsSummary
import org.umn.wargahub.data.AuthState
import org.umn.wargahub.data.PendingLaporanRepository
import org.umn.wargahub.data.ProfileRepository
import org.umn.wargahub.data.UserProfile

data class AccountUiState(
    val userId: String? = null,
    val isInitializing: Boolean = true,
    val isLoading: Boolean = false,
    val profile: UserProfile? = null,
    val errorMessage: String? = null,
    val isReportsLoading: Boolean = false,
    val reportsSummary: AccountReportsSummary? = null,
    val reportsErrorMessage: String? = null
)

class AccountViewModel(
    authState: StateFlow<AuthState>,
    private val repository: ProfileRepository,
    private val reportsRepository: AccountReportsRepository,
    pendingRepository: PendingLaporanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    private val refreshRequests = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                authState,
                refreshRequests,
                pendingRepository.observeSyncedCount()
                    .distinctUntilChanged()
                    .catch { emit(-1) }
            ) { session, _, _ ->
                session
            }.collectLatest { session ->
                when (session) {
                    AuthState.Initializing -> {
                        _uiState.value = AccountUiState()
                    }

                    AuthState.SignedOut -> {
                        _uiState.value = AccountUiState(
                            isInitializing = false
                        )
                    }

                    is AuthState.SignedIn -> {
                        loadAccount(session.userId)
                    }

                    is AuthState.SessionUnavailable -> {
                        val previous = _uiState.value

                        _uiState.value = AccountUiState(
                            userId = session.userId,
                            isInitializing = false,
                            profile = previous.profile
                                ?.takeIf { it.id == session.userId },
                            reportsSummary = previous.reportsSummary
                                ?.takeIf { it.userId == session.userId },
                            errorMessage =
                                "Sesi belum tersedia. Periksa koneksi internet."
                        )
                    }
                }
            }
        }
    }

    fun refresh() {
        refreshRequests.update { it + 1 }
    }

    private suspend fun loadAccount(userId: String) = coroutineScope {
        val previous = _uiState.value

        _uiState.value = AccountUiState(
            userId = userId,
            isInitializing = false,
            isLoading = true,
            profile = previous.profile?.takeIf { it.id == userId },
            isReportsLoading = true,
            reportsSummary = previous.reportsSummary
                ?.takeIf { it.userId == userId }
        )

        launch {
            try {
                val profile = repository.fetchProfile(userId)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profile = profile,
                        errorMessage = if (profile == null) {
                            "Profil akun belum ditemukan."
                        } else {
                            null
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage =
                            "Gagal memuat profil. Periksa koneksi dan coba lagi."
                    )
                }
            }
        }

        launch {
            try {
                val summary = reportsRepository.fetchSummary(userId)

                _uiState.update {
                    it.copy(
                        isReportsLoading = false,
                        reportsSummary = summary,
                        reportsErrorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isReportsLoading = false,
                        reportsErrorMessage =
                            "Gagal memuat laporan akun. Coba lagi."
                    )
                }
            }
        }
    }
}