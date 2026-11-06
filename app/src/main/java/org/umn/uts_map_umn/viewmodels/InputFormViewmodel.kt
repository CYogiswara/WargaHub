package org.umn.uts_map_umn.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import org.umn.uts_map_umn.configs.REPORTS_TABLE
import org.umn.uts_map_umn.configs.ReportModel
import org.umn.uts_map_umn.configs.supabase

class InputFormViewmodel : ViewModel() {

    // ── Form field states ──────────────────────────────────────
    var title by mutableStateOf("")
    var location by mutableStateOf("")
    var description by mutableStateOf("")
    var selectedTags by mutableStateOf(listOf("Traffic"))

    // ── Error states (null = tidak ada error) ─────────────────
    var titleError by mutableStateOf<String?>(null)
    var locationError by mutableStateOf<String?>(null)
    var descriptionError by mutableStateOf<String?>(null)

    // ── UI state ──────────────────────────────────────────────
    var isLoading by mutableStateOf(false)
    var submitError by mutableStateOf<String?>(null)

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
    fun submit(mediaUrl: String? = null, onSuccess: () -> Unit) {
        if (isLoading || !validate()) return

        isLoading = true
        submitError = null
        viewModelScope.launch {
            try {
                supabase.from(REPORTS_TABLE).insert(
                    ReportModel(
                        title = title.trim(),
                        description = description.trim(),
                        locationName = location.trim(),
                        tags = selectedTags,
                        mediaUrl = mediaUrl?.takeIf { it.isNotBlank() },
                    )
                )
                onSuccess()
            } catch (e: Exception) {
                submitError = "Gagal mengirim laporan: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
