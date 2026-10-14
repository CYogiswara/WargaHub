package org.umn.uts_map_umn.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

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
}
