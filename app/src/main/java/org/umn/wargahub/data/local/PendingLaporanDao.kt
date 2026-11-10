package org.umn.wargahub.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.SyncStatus

@Dao
interface PendingLaporanDao {

    @Insert
    suspend fun insert(laporan: PendingLaporan): Long

    @Query("""
        SELECT * FROM pending_laporan
        WHERE syncStatus != 'SYNCED'
        ORDER BY createdAt DESC, localId DESC
    """)
    fun observePending(): Flow<List<PendingLaporan>>

    @Query("""
        UPDATE pending_laporan
        SET syncStatus = :status, lastError = :lastError
        WHERE submissionId = :submissionId
    """)
    suspend fun updateSyncStatus(
        submissionId: String,
        status: SyncStatus,
        lastError: String?
    ): Int

    @Query("""
        SELECT * FROM pending_laporan
        WHERE submissionId = :submissionId
        AND syncStatus != 'SYNCED'
    """)
    suspend fun findPendingBySubmissionId(submissionId: String): PendingLaporan?

    @Query("SELECT COUNT(*) FROM pending_laporan WHERE syncStatus = 'SYNCED'")
    fun observeSyncedCount(): Flow<Int>
}