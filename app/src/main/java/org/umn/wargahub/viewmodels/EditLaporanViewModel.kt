package org.umn.wargahub.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.data.LaporanRepository
import org.umn.wargahub.data.ReportUpdate
import android.util.Log
import org.umn.wargahub.BuildConfig

class EditLaporanViewModel(
    val original: LaporanItem
) : ViewModel() {

    var title by mutableStateOf(original.title)
    var location by mutableStateOf(original.location)
        private set
    var latitude by mutableStateOf(original.latitude)
        private set
    var longitude by mutableStateOf(original.longitude)
        private set
    var description by mutableStateOf(original.description)
    var selectedTags by mutableStateOf(original.tags)
        private set

    var titleError by mutableStateOf<String?>(null)
    var locationError by mutableStateOf<String?>(null)
    var descriptionError by mutableStateOf<String?>(null)

    var isSaving by mutableStateOf(false)
        private set
    var saveError by mutableStateOf<String?>(null)
        private set

    val hasChanges: Boolean
        get() = title.trim() != original.title ||
                description.trim() != original.description ||
                location.trim() != original.location ||
                latitude != original.latitude ||
                longitude != original.longitude ||
                selectedTags != original.tags

    fun updateIncidentLocation(name: String, lat: Double?, lng: Double?) {
        location = name.trim()
        latitude = lat
        longitude = lng
        locationError = null
    }

    fun toggleTag(tag: String) {
        selectedTags = if (selectedTags.contains(tag)) {
            selectedTags - tag
        } else {
            selectedTags + tag
        }
    }

    private fun validate(): Boolean {
        titleError = if (title.isBlank()) "Judul tidak boleh kosong" else null
        locationError = if (location.isBlank()) "Lokasi tidak boleh kosong" else null
        descriptionError = if (description.isBlank()) "Deskripsi tidak boleh kosong" else null

        return titleError == null && locationError == null && descriptionError == null
    }

    fun save(onSaved: (LaporanItem) -> Unit) {
        if (isSaving) return

        saveError = null
        if (!validate()) return

        val changes = ReportUpdate(
            title = title.trim(),
            description = description.trim(),
            locationName = location.trim(),
            latitude = latitude,
            longitude = longitude,
            tags = selectedTags.toList()
        )

        isSaving = true

        viewModelScope.launch {
            val updated = try {
                val saved = LaporanRepository.updateReport(
                    original.idLaporan,
                    changes
                )

                if (saved.userId == original.userId) {
                    saved.copy(reporter = original.reporter)
                } else {
                    saved
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    Log.e("WargaHubEdit", "Gagal menyimpan laporan", e)
                }

                saveError = "Gagal menyimpan perubahan: ${e.message}"
                return@launch
            } finally {
                isSaving = false
            }

            onSaved(updated)
        }
    }
}
