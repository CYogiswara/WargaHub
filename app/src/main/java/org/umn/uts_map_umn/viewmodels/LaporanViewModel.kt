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

    // TODO: Ganti loadDummyData() dengan observasi Flow dari repository:
    //   viewModelScope.launch {
    //       repository.getPendingLaporanFlow().collect { list ->
    //           _uiState.update { it.copy(pendingList = list) }
    //       }
    //   }
    private fun loadDummyData() {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            state.copy(
                isOffline = true,
                pendingList = listOf(
                    PendingLaporan(
                        localId = 1,
                        title = "Macet karna perbaikan jalan",
                        location = "Depan UMN",
                        tags = listOf("Traffic"),
                        description = "Ada perbaikan jalan di depan UMN, kemacetan panjang hingga 2 km ke arah Serpong.",
                        createdAt = now - 2 * 60 * 1000L,
                        syncStatus = SyncStatus.PENDING
                    ),
                    PendingLaporan(
                        localId = 2,
                        title = "Nemu Spot Cafe Baru",
                        location = "Gading Serpong",
                        tags = listOf("Event"),
                        description = "Ada cafe baru buka di area Gading Serpong, konsepnya outdoor dan ada live music setiap malam.",
                        createdAt = now - 2 * 60 * 60 * 1000L,
                        syncStatus = SyncStatus.FAILED,
                        lastError = "Koneksi terputus saat upload"
                    )
                )
            )
        }
    }

    // Tambah laporan baru ke antrian pending.
    // TODO: Simpan ke local storage via repository.insert(laporan)
    fun addPendingLaporan(laporan: PendingLaporan) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(pendingList = state.pendingList + laporan)
            }
        }
    }

    // Hapus laporan dari antrian (misal setelah berhasil sync).
    // TODO: Hapus dari local storage via repository.delete(localId)
    fun removePendingLaporan(localId: Int) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(pendingList = state.pendingList.filter { it.localId != localId })
            }
        }
    }

    // Trigger sync semua laporan pending ke server.
    // TODO: Panggil repository.syncAll() saat backend diintegrasikan
    fun syncPendingLaporan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            // TODO: repository.syncAll()
            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    // Update status koneksi dari NetworkMonitor.
    // TODO: Inject NetworkMonitor dan observasi secara otomatis
    fun setOfflineStatus(isOffline: Boolean) {
        _uiState.update { it.copy(isOffline = isOffline) }
    }
}
