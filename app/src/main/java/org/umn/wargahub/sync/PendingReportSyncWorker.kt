package org.umn.wargahub.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import org.umn.wargahub.configs.supabase
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.PendingLaporanRepository
import org.umn.wargahub.data.SyncStatus
import org.umn.wargahub.data.local.PendingLaporanDao
import org.umn.wargahub.data.local.WargaHubDatabase
import android.util.Log
import com.russhwolf.settings.BuildConfig

class PendingReportSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val submissionId = inputData.getString(
            PendingReportSyncScheduler.SUBMISSION_ID_KEY
        ) ?: return Result.failure()

        return try {
            val dao = WargaHubDatabase.getInstance(applicationContext)
                .pendingLaporanDao()

            val laporan = dao.findPendingBySubmissionId(submissionId)
                ?: return Result.success()

            supabase.auth.awaitInitialization()

            val ownerId = laporan.userId
            val activeUserId = supabase.auth.currentUserOrNull()?.id

            if (ownerId.isNullOrBlank() || activeUserId != ownerId) {
                return waitForOwner(dao, laporan)
            }

            if (laporan.syncStatus == SyncStatus.WAITING_AUTH) {
                val updatedRows = dao.updateSyncStatus(
                    submissionId = laporan.submissionId,
                    status = SyncStatus.PENDING,
                    lastError = null
                )

                check(updatedRows == 1) {
                    "Status laporan gagal dipersiapkan untuk pengiriman."
                }
            }

            val repository = PendingLaporanRepository(dao)
            val sent = repository.sync(laporan)

            if (sent) {
                Result.success()
            } else if (supabase.auth.currentUserOrNull()?.id != ownerId) {
                // Sesi bisa berubah ketika request sedang berlangsung.
                waitForOwner(dao, laporan)
            } else {
                retryOrFail()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.e(
                    "WargaHubSync",
                    "Worker gagal pada percobaan ${runAttemptCount + 1}",
                    e
                )
            }

            retryOrFail()
        }
    }

    private suspend fun waitForOwner(
        dao: PendingLaporanDao,
        laporan: PendingLaporan
    ): Result {
        val message = if (laporan.userId.isNullOrBlank()) {
            "Laporan lama belum memiliki identitas pemilik."
        } else {
            "Masuk dengan akun pembuat laporan untuk melanjutkan pengiriman."
        }

        val updatedRows = dao.updateSyncStatus(
            submissionId = laporan.submissionId,
            status = SyncStatus.WAITING_AUTH,
            lastError = message
        )

        check(updatedRows == 1) {
            "Status menunggu akun gagal disimpan."
        }

        // Pekerjaan ini selesai; laporan tetap tersimpan dan belum terkirim.
        // Jadwal baru akan dibuat ketika sesi pemilik tersedia.
        return Result.success()
    }

    private fun retryOrFail(): Result =
        if (runAttemptCount < 2) Result.retry() else Result.failure()
}