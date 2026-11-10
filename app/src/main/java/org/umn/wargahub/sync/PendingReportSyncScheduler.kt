package org.umn.wargahub.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
import androidx.work.WorkInfo
import kotlinx.coroutines.flow.Flow

object PendingReportSyncScheduler {

    internal const val SUBMISSION_ID_KEY = "submission_id"

    fun enqueue(context: Context, submissionId: String): Operation {
        val request = OneTimeWorkRequestBuilder<PendingReportSyncWorker>()
            .setInputData(workDataOf(SUBMISSION_ID_KEY to submissionId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, TimeUnit.SECONDS)
            .build()

        return WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                workName(submissionId),
                ExistingWorkPolicy.KEEP,
                request
            )
    }

    private fun workName(submissionId: String): String =
        "sync-report-$submissionId"

    fun observeWork(context: Context, submissionId: String): Flow<List<WorkInfo>> =
        WorkManager.getInstance(context.applicationContext)
            .getWorkInfosForUniqueWorkFlow(workName(submissionId))
}