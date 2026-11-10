package org.umn.wargahub.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import org.umn.wargahub.data.PendingLaporanRepository
import org.umn.wargahub.data.local.WargaHubDatabase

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

            val repository = PendingLaporanRepository(dao)
            if (repository.sync(laporan)) Result.success() else retryOrFail()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            retryOrFail()
        }
    }

    private fun retryOrFail(): Result =
        if (runAttemptCount < 2) Result.retry() else Result.failure()
}