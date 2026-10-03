package org.umn.uts_map_umn.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.uts_map_umn.data.PendingLaporan
import org.umn.uts_map_umn.data.SyncStatus

// ============================================================
// LaporanViewModel.kt
//
// ViewModel untuk LaporanPage (tab Laporan Pending & Laporan Kamu).
//
// Arsitektur Offline (roadmap):
//   1. Inject LaporanRepository (abstraksi Room DAO + Supabase)
//   2. Observasi NetworkMonitor (ConnectivityManager / WorkManager)
//   3. Saat online, trigger SyncWorker untuk upload semua PENDING
//   4. Update SyncStatus di Room → UI ter-refresh via StateFlow
// ============================================================

data class LaporanUiState(
    val pendingList: List<PendingLaporan> = emptyList(),
    val isOffline: Boolean = false,
    val isSyncing: Boolean = false
)

class LaporanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    init {
        loadDummyData()
    }

    // ----------------------------------------------------------
    // Saat Room & Repository diintegrasikan, ganti loadDummyData()
    // dengan observasi Flow dari DAO:
    //
    //   viewModelScope.launch {
    //       repository.getPendingLaporanFlow().collect { list ->
    //           _uiState.update { it.copy(pendingList = list) }
    //       }
    //   }
    // ----------------------------------------------------------
    private fun loadDummyData() {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            state.copy(
                isOffline = true, // Simulasi kondisi offline untuk preview
                pendingList = listOf(
                    PendingLaporan(
                        localId = 1,
                        title = "Macet karna perbaikan jalan",
                        location = "Depan UMN",
                        tags = listOf("Traffic"),
                        description = "Ada perbaikan jalan di depan UMN, kemacetan panjang hingga 2 km ke arah Serpong.",
                        createdAt = now - 2 * 60 * 1000L, // 2 menit lalu
                        syncStatus = SyncStatus.PENDING
                    ),
                    PendingLaporan(
                        localId = 2,
                        title = "Nemu Spot Cafe Baru",
                        location = "Gading Serpong",
                        tags = listOf("Event"),
                        description = "Ada cafe baru buka di area Gading Serpong, konsepnya outdoor dan ada live music setiap malam.",
                        createdAt = now - 2 * 60 * 60 * 1000L, // 2 jam lalu
                        syncStatus = SyncStatus.FAILED,
                        lastError = "Koneksi terputus saat upload"
                    )
                )
            )
        }
    }

    /**
     * Tambah laporan baru ke antrian pending.
     * Dipanggil dari FormAddLaporan saat user submit dalam kondisi offline.
     *
     * TODO: Simpan ke Room DB via Repository.
     */
    fun addPendingLaporan(laporan: PendingLaporan) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(pendingList = state.pendingList + laporan)
            }
            // TODO: repository.insertPendingLaporan(laporan)
        }
    }

    /**
     * Hapus laporan dari antrian pending (misal setelah berhasil sync).
     *
     * TODO: Hapus dari Room via Repository.
     */
    fun removePendingLaporan(localId: Int) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(pendingList = state.pendingList.filter { it.localId != localId })
            }
            // TODO: repository.deletePendingLaporan(localId)
        }
    }

    /**
     * Trigger manual sync — kirim semua laporan pending ke Supabase.
     * Dipanggil saat user pull-to-refresh atau saat network kembali tersedia.
     *
     * TODO: Panggil SyncWorker atau repository.syncAll()
     */
    fun syncPendingLaporan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            // TODO: repository.syncAll()
            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    /**
     * Update status koneksi. Dipanggil dari NetworkMonitor callback.
     *
     * TODO: Inject NetworkMonitor dan observasi secara otomatis.
     */
    fun setOfflineStatus(isOffline: Boolean) {
        _uiState.update { it.copy(isOffline = isOffline) }
    }
}
