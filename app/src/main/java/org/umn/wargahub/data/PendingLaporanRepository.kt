package org.umn.wargahub.data

import kotlinx.coroutines.flow.Flow
import org.umn.wargahub.data.local.PendingLaporanDao
import kotlinx.coroutines.CancellationException
import android.util.Log
import org.umn.wargahub.BuildConfig

class PendingLaporanRepository(
    private val dao: PendingLaporanDao
) {
    fun observePending(): Flow<List<PendingLaporan>> =
        dao.observePending()

    suspend fun enqueue(laporan: PendingLaporan): Long =
        dao.insert(laporan)

    suspend fun sync(laporan: PendingLaporan): Boolean {
        val errorMessage = try {
            LaporanRepository.sendPendingReport(laporan)
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.e(
                    "WargaHubSync",
                    "Pengiriman laporan gagal",
                    e
                )
            }

            "Gagal mengirim laporan. Coba lagi saat koneksi tersedia."
        }

        val status = if (errorMessage == null) SyncStatus.SYNCED else SyncStatus.FAILED
        val updatedRows = dao.updateSyncStatus(
            submissionId = laporan.submissionId,
            status = status,
            lastError = errorMessage
        )

        check(updatedRows == 1) { "Status laporan lokal gagal diperbarui." }
        if (status == SyncStatus.SYNCED) LocalMediaStore.delete(laporan.localMediaPath)
        return status == SyncStatus.SYNCED
    }

    fun observeSyncedCount(): Flow<Int> = dao.observeSyncedCount()
}