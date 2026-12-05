package org.umn.wargahub.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.PendingLaporanRepository
import android.content.Context
import org.umn.wargahub.data.LocalMediaStore
import org.umn.wargahub.data.AuthRepository

class InputFormViewmodel(
    private val repository: PendingLaporanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // ── Form field states ──────────────────────────────────────
    var title by mutableStateOf("")
    var location by mutableStateOf("")
    var latitude by mutableStateOf<Double?>(null)
    var longitude by mutableStateOf<Double?>(null)
    var roadName by mutableStateOf<String?>(null)
    var description by mutableStateOf("")
    var selectedTags by mutableStateOf(listOf("Traffic"))
    var selectedImageUri by mutableStateOf<android.net.Uri?>(null)

    // ── Error states (null = tidak ada error) ─────────────────
    var titleError by mutableStateOf<String?>(null)
    var locationError by mutableStateOf<String?>(null)
    var descriptionError by mutableStateOf<String?>(null)

    // ── UI state ──────────────────────────────────────────────
    var isLoading by mutableStateOf(false)
    var submitError by mutableStateOf<String?>(null)

    fun updateIncidentLocation(
        name: String,
        lat: Double?,
        lng: Double?,
        road: String? = null
    ) {
        location = name.trim()
        latitude = lat
        longitude = lng
        roadName = road
        locationError = null
    }

    fun toggleTag(tag: String) {
        selectedTags = if (selectedTags.contains(tag)) {
            selectedTags - tag
        } else {
            selectedTags + tag
        }
    }

    fun validate(): Boolean {
        titleError = if (title.isBlank()) "Judul tidak boleh kosong" else null
        locationError = if (location.isBlank()) "Lokasi tidak boleh kosong" else null
        descriptionError = if (description.isBlank()) "Deskripsi tidak boleh kosong" else null

        return titleError == null && locationError == null && descriptionError == null
    }

    // Validasi lalu kirim laporan ke Supabase. onSuccess dipanggil di main thread
    // setelah insert berhasil.


    // Simpan laporan dan identitas pemilik ke Room.
    // onSuccess menerima submissionId setelah penyimpanan berhasil.
    fun submit(context: Context, onSuccess: (String) -> Unit) {
        if (isLoading) return

        submitError = null

        val ownerId = authRepository.currentUserIdOrNull()
        if (ownerId.isNullOrBlank()) {
            submitError = "Sesi akun belum tersedia. Silakan masuk terlebih dahulu."
            return
        }

        if (!validate()) return

        val appContext = context.applicationContext
        val imageUri = selectedImageUri

        // Bekukan input dan pemilik sebelum proses penyimpanan dimulai.
        val laporan = PendingLaporan(
            userId = ownerId,
            title = title.trim(),
            location = location.trim(),
            latitude = latitude,
            longitude = longitude,
            description = description.trim(),
            tags = selectedTags.toList()
        )

        isLoading = true

        viewModelScope.launch {
            var mediaPath: String? = null

            try {
                mediaPath = imageUri?.let {
                    LocalMediaStore.copyToAppStorage(
                        appContext,
                        it,
                        laporan.submissionId
                    )
                }

                repository.enqueue(
                    laporan.copy(localMediaPath = mediaPath)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LocalMediaStore.delete(mediaPath)
                submitError = "Gagal menyimpan laporan di perangkat. Coba lagi."
                return@launch
            } finally {
                isLoading = false
            }

            onSuccess(laporan.submissionId)
        }
    }
}
