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
}
