package org.umn.uts_map_umn.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.uts_map_umn.data.LaporanItem
import org.umn.uts_map_umn.data.LaporanRepository

// State feed laporan dari Supabase. Dipakai bersama oleh HomePage & LaporanDetailPage.
class FeedViewModel : ViewModel() {

    var laporanList by mutableStateOf<List<LaporanItem>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        refresh()
    }

    fun refresh() {
        if (isLoading) return
        isLoading = true
        error = null
        viewModelScope.launch {
            try {
                laporanList = LaporanRepository.fetchLaporan()
            } catch (e: Exception) {
                error = "Gagal memuat laporan: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun findById(id: Int): LaporanItem? = laporanList.find { it.idLaporan == id }
}
