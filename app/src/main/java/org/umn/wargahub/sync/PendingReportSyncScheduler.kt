package org.umn.wargahub.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

object PendingReportSyncScheduler {

    internal const val SUBMISSION_ID_KEY = "submission_id"

    fun enqueue(context: Context, submissionId: String): Operation =
        schedule(context, submissionId, ExistingWorkPolicy.KEEP)

    fun resume(context: Context, submissionId: String): Operation =
        schedule(
            context,
            submissionId,
            ExistingWorkPolicy.APPEND_OR_REPLACE
        )

    private fun schedule(
        context: Context,
        submissionId: String,
        policy: ExistingWorkPolicy
    ): Operation {
        val request = OneTimeWorkRequestBuilder<PendingReportSyncWorker>()
            .setInputData(workDataOf(SUBMISSION_ID_KEY to submissionId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                30L,
                TimeUnit.SECONDS
            )
            .build()

        return WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                workName(submissionId),
                policy,
                request
            )
    }

    private fun workName(submissionId: String): String =
        "sync-report-$submissionId"

    fun observeWork(
        context: Context,
        submissionId: String
    ): Flow<List<WorkInfo>> =
        WorkManager.getInstance(context.applicationContext)
            .getWorkInfosForUniqueWorkFlow(workName(submissionId))
}