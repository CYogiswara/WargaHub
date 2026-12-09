package org.umn.wargahub.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.data.LaporanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import org.umn.wargahub.data.PendingLaporanRepository

// State feed laporan dari Supabase. Dipakai bersama oleh HomePage & LaporanDetailPage.
class FeedViewModel(
    private val pendingRepository: PendingLaporanRepository
) : ViewModel() {

    var laporanList by mutableStateOf<List<LaporanItem>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var refreshRequested = false

    init {
        viewModelScope.launch {
            pendingRepository.observeSyncedCount()
                .distinctUntilChanged()
                .catch { refresh() }
                .collect { refresh() }
        }
    }

    fun refresh() {
        if (isLoading) {
            refreshRequested = true
            return
        }

        isLoading = true

        viewModelScope.launch {
            try {
                do {
                    refreshRequested = false
                    error = null

                    try {
                        laporanList = LaporanRepository.fetchLaporan()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        error = "Gagal memuat laporan: ${e.message}"
                    }
                } while (refreshRequested)
            } finally {
                isLoading = false
            }
        }
    }

    fun findById(id: Int): LaporanItem? = laporanList.find { it.idLaporan == id }

    var likedReportIds by mutableStateOf<Set<Int>>(emptySet())
        private set

    fun toggleLike(idLaporan: Int, userUuid: String? = null) {
        val currentList = laporanList.toMutableList()
        val index = currentList.indexOfFirst { it.idLaporan == idLaporan }
        if (index != -1) {
            val item = currentList[index]
            val activeUuid = userUuid?.takeIf { it.isNotBlank() } ?: "anonymous-device"
            val currentLikedBy = item.likedBy.toMutableList()
            val alreadyLiked = currentLikedBy.contains(activeUuid) || likedReportIds.contains(idLaporan) || (userUuid != null && item.likedBy.contains(userUuid))

            val updatedLikedBy = if (alreadyLiked) {
                currentLikedBy.filterNot { it == activeUuid || (userUuid != null && it == userUuid) }
            } else {
                currentLikedBy + activeUuid
            }

            val newIsLiked = !alreadyLiked
            likedReportIds = if (newIsLiked) likedReportIds + idLaporan else likedReportIds - idLaporan

            val uniqueCount = updatedLikedBy.distinct().size
            currentList[index] = item.copy(likedBy = updatedLikedBy, likes = uniqueCount)
            laporanList = currentList

            viewModelScope.launch {
                try {
                    LaporanRepository.updateLikedBy(idLaporan, updatedLikedBy)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Handle exception silently
                }
            }
        }
    }

    // ── Hapus laporan (hanya laporan online milik akun aktif) ─────────
    var deletingId by mutableStateOf<Int?>(null)
        private set
    var deleteError by mutableStateOf<String?>(null)
        private set

    fun replaceLaporan(updated: LaporanItem) {
        laporanList = laporanList.map {
            if (it.idLaporan == updated.idLaporan) updated else it
        }
    }

    fun deleteLaporan(laporan: LaporanItem, onDeleted: () -> Unit) {
        if (deletingId != null) return

        deletingId = laporan.idLaporan
        deleteError = null

        viewModelScope.launch {
            try {
                LaporanRepository.deleteReport(laporan)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deleteError = "Gagal menghapus laporan: ${e.message}"
                return@launch
            } finally {
                deletingId = null
            }

            onDeleted()
            laporanList = laporanList.filterNot { it.idLaporan == laporan.idLaporan }
        }
    }

    fun clearDeleteError() {
        deleteError = null
    }
}
