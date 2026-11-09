package org.umn.wargahub.data

import kotlinx.coroutines.flow.Flow
import org.umn.wargahub.data.local.PendingLaporanDao

class PendingLaporanRepository(
    private val dao: PendingLaporanDao
) {
    fun observePending(): Flow<List<PendingLaporan>> =
        dao.observePending()

    suspend fun enqueue(laporan: PendingLaporan): Long =
        dao.insert(laporan)
}