package org.umn.wargahub.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.PendingLaporanRepository

data class LaporanUiState(
    val pendingList: List<PendingLaporan> = emptyList(),
    val errorMessage: String? = null
)

class LaporanViewModel(
    private val repository: PendingLaporanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observePending()
                .catch {
                    _uiState.update { state ->
                        state.copy(
                            errorMessage = "Gagal membaca laporan dari perangkat."
                        )
                    }
                }
                .collect { laporan ->
                    _uiState.update { state ->
                        state.copy(
                            pendingList = laporan,
                            errorMessage = null
                        )
                    }
                }
        }
    }
}