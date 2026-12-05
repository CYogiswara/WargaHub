package org.umn.wargahub.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.wargahub.data.AuthState
import org.umn.wargahub.data.ProfileRepository
import org.umn.wargahub.data.UserProfile
import android.content.Context
import android.net.Uri
import org.umn.wargahub.data.AvatarRepository
import org.umn.wargahub.data.UploadedAvatar
import android.util.Log
import org.umn.wargahub.BuildConfig

data class EditProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val sessionMatches: Boolean = false,
    val hasProfile: Boolean = false,
    val displayName: String = "",
    val username: String = "",
    val location: String = "",
    val displayNameError: String? = null,
    val usernameError: String? = null,
    val errorMessage: String? = null,
    val savedProfile: UserProfile? = null,
    val avatarUrl: String? = null,
    val selectedAvatarUri: Uri? = null,
    val avatarErrorMessage: String? = null,
    val avatarSavedVersion: Int = 0
)

class EditProfileViewModel(
    private val ownerId: String,
    private val repository: ProfileRepository,
    private val authState: StateFlow<AuthState>,
    private val avatarRepository: AvatarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var saveJob: Job? = null
    private var uploadedAvatar: UploadedAvatar? = null

    init {
        viewModelScope.launch {
            authState
                .map { state ->
                    (state as? AuthState.SignedIn)?.userId == ownerId
                }
                .distinctUntilChanged()
                .collect { matches ->
                    loadJob?.cancel()
                    saveJob?.cancel()
                    uploadedAvatar = null

                    if (matches) {
                        loadProfile()
                    } else {
                        _uiState.value = EditProfileUiState(
                            isLoading = false,
                            errorMessage =
                                "Sesi akun berubah. Buka kembali edit profil dari akun aktif."
                        )
                    }
                }
        }
    }

    fun refresh() {
        if (_uiState.value.isSaving) return
        if (!isOwnerSignedIn()) return

        loadJob?.cancel()
        loadProfile()
    }

    fun updateDisplayName(value: String) {
        updateForm {
            it.copy(
                displayName = value,
                displayNameError = null,
                errorMessage = null
            )
        }
    }

    fun updateUsername(value: String) {
        updateForm {
            it.copy(
                username = value,
                usernameError = null,
                errorMessage = null
            )
        }
    }

    fun updateLocation(value: String) {
        updateForm {
            it.copy(
                location = value,
                errorMessage = null
            )
        }
    }

    private fun updateForm(
        transform: (EditProfileUiState) -> EditProfileUiState
    ) {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isSaving ||
            !state.hasProfile ||
            !state.sessionMatches ||
            !isOwnerSignedIn()
        ) return

        _uiState.update(transform)
    }

    fun save() {
        val input = _uiState.value

        if (
            input.isLoading ||
            input.isSaving ||
            !input.hasProfile ||
            !input.sessionMatches ||
            input.savedProfile != null
        ) return

        if (!isOwnerSignedIn()) {
            _uiState.update {
                it.copy(errorMessage = "Silakan masuk kembali sebelum menyimpan.")
            }
            return
        }

        if (input.selectedAvatarUri != null) {
            _uiState.update {
                it.copy(
                    avatarErrorMessage =
                        "Simpan atau batalkan pilihan foto sebelum menyimpan perubahan profil."
                )
            }
            return
        }

        val nameError = if (input.displayName.isBlank()) {
            "Nama tidak boleh kosong"
        } else {
            null
        }

        _uiState.update {
            it.copy(
                displayNameError = nameError,
                usernameError = null,
                errorMessage = null
            )
        }

        if (nameError != null) return

        _uiState.update { it.copy(isSaving = true) }

        saveJob = viewModelScope.launch {
            try {
                val profile = repository.updateProfile(
                    userId = ownerId,
                    displayName = input.displayName,
                    username = input.username,
                    location = input.location
                )

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        savedProfile = profile
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: PostgrestRestException) {
                _uiState.update {
                    if (e.code == "23505") {
                        it.copy(
                            isSaving = false,
                            usernameError = "Username sudah digunakan akun lain."
                        )
                    } else {
                        it.copy(
                            isSaving = false,
                            errorMessage =
                                "Perubahan profil ditolak. Periksa data dan sesi akun."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage =
                            "Gagal menyimpan profil. Periksa koneksi dan coba lagi."
                    )
                }
            }
        }
    }

    private fun loadProfile() {
        _uiState.value = EditProfileUiState(
            sessionMatches = true
        )

        loadJob = viewModelScope.launch {
            try {
                val profile = repository.fetchProfile(ownerId)

                _uiState.value = EditProfileUiState(
                    isLoading = false,
                    sessionMatches = true,
                    hasProfile = profile != null,
                    displayName = profile?.displayName.orEmpty(),
                    username = profile?.username.orEmpty(),
                    location = profile?.location.orEmpty(),
                    avatarUrl = profile?.avatarUrl,
                    errorMessage = if (profile == null) {
                        "Profil akun belum ditemukan."
                    } else {
                        null
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = EditProfileUiState(
                    isLoading = false,
                    sessionMatches = true,
                    errorMessage =
                        "Gagal memuat profil. Periksa koneksi dan coba lagi."
                )
            }
        }
    }

    fun selectAvatar(uri: Uri?) {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isSaving ||
            !state.hasProfile ||
            !state.sessionMatches ||
            !isOwnerSignedIn()
        ) return

        if (uri != state.selectedAvatarUri) {
            uploadedAvatar = null
        }

        _uiState.update {
            it.copy(
                selectedAvatarUri = uri,
                avatarErrorMessage = null
            )
        }
    }

    fun saveAvatar(context: Context) {
        val input = _uiState.value
        val uri = input.selectedAvatarUri ?: return

        if (
            input.isLoading ||
            input.isSaving ||
            !input.hasProfile ||
            !input.sessionMatches
        ) return

        if (!isOwnerSignedIn()) {
            _uiState.update {
                it.copy(
                    avatarErrorMessage = "Silakan masuk kembali sebelum menyimpan foto."
                )
            }
            return
        }

        val appContext = context.applicationContext

        _uiState.update {
            it.copy(
                isSaving = true,
                avatarErrorMessage = null
            )
        }

        saveJob = viewModelScope.launch {
            try {
                val avatar = uploadedAvatar ?: avatarRepository.upload(
                    context = appContext,
                    ownerId = ownerId,
                    uri = uri
                ).also {
                    uploadedAvatar = it
                }

                val updatedProfile = repository.updateAvatar(
                    userId = ownerId,
                    avatar = avatar
                )

                uploadedAvatar = null

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        avatarUrl = updatedProfile.avatarUrl,
                        selectedAvatarUri = null,
                        avatarErrorMessage = null,
                        avatarSavedVersion = it.avatarSavedVersion + 1
                    )
                }

                cleanupPreviousAvatar(
                    previousUrl = input.avatarUrl,
                    currentUrl = updatedProfile.avatarUrl
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        avatarErrorMessage = e.message
                            ?: "Foto tidak dapat digunakan."
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        avatarErrorMessage =
                            "Foto belum berhasil disimpan. Periksa koneksi dan coba lagi."
                    )
                }
            }
        }
    }

    private fun cleanupPreviousAvatar(
        previousUrl: String?,
        currentUrl: String?
    ) {
        if (currentUrl.isNullOrBlank() || previousUrl == currentUrl) return

        viewModelScope.launch {
            try {
                val previousPath = avatarRepository.ownedObjectPathOrNull(
                    ownerId = ownerId,
                    publicUrl = previousUrl
                ) ?: return@launch

                // Pastikan server masih menunjuk foto baru sebelum membersihkan.
                val confirmedProfile = repository.fetchProfile(ownerId)

                if (confirmedProfile?.avatarUrl != currentUrl) {
                    return@launch
                }

                avatarRepository.deleteOwnedAvatar(
                    ownerId = ownerId,
                    objectPath = previousPath
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    Log.w(
                        "WargaHubAvatar",
                        "Foto baru tersimpan, tetapi avatar lama belum dibersihkan.",
                        e
                    )
                }
            }
        }
    }

    private fun isOwnerSignedIn(): Boolean =
        (authState.value as? AuthState.SignedIn)?.userId == ownerId
}