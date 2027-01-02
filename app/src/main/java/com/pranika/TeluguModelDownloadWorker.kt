package com.pranika

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.ExistingWorkPolicy
import androidx.work.BackoffPolicy
import java.util.concurrent.TimeUnit

/**
 * Persistent, network-constrained preparation of the on-device Telugu model.
 * WorkManager keeps this task alive across screen changes and process restarts.
 * ML Kit owns the model transfer and does not expose byte-level transfer metrics.
 */
class TeluguModelDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        setProgress(Data.Builder().putString("stage", "Preparing Telugu offline translation…").build())
        PranithyaTranslationEngine.initialize(applicationContext)
        return try {
            PranithyaTranslationEngine.prepareModelInBackground()
            setProgress(Data.Builder().putString("stage", "Telugu offline translation is ready.").build())
            Result.success()
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            PranithyaTranslationEngine.reportBackgroundDownloadFailure()
            setProgress(Data.Builder().putString("stage", "Telugu model download failed. Will retry.").build())
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "pranithya-telugu-model-download"

        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<TeluguModelDownloadWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
