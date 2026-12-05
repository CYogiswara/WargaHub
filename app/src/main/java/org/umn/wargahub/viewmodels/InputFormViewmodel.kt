package org.umn.wargahub.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.PendingLaporanRepository
import android.content.Context
import org.umn.wargahub.data.LocalMediaStore
import java.util.UUID

class InputFormViewmodel(
    private val repository: PendingLaporanRepository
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
    fun submit(context: Context, onSuccess: (String) -> Unit) {
        if (isLoading || !validate()) return

        val appContext = context.applicationContext
        val submissionId = UUID.randomUUID().toString()
        val imageUri = selectedImageUri

        isLoading = true
        submitError = null

        viewModelScope.launch {
            var mediaPath: String? = null
            try {
                mediaPath = imageUri?.let {
                    LocalMediaStore.copyToAppStorage(appContext, it, submissionId)
                }
                repository.enqueue(
                    PendingLaporan(
                        submissionId = submissionId,
                        title = title.trim(),
                        location = location.trim(),
                        latitude = latitude,
                        longitude = longitude,
                        description = description.trim(),
                        tags = selectedTags.toList(),
                        localMediaPath = mediaPath
                    )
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

            onSuccess(submissionId)
        }
    }
}
