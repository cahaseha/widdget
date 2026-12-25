package com.sincan.cagrinobetwidget

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class DutyRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val doctorName = DutyPrefs.getDoctorName(applicationContext)
            val dutyResult = ScheduleParser.fetchTodayDuty(doctorName = doctorName)
            val displayText = ScheduleParser.formatWidgetText(dutyResult)
            DutyPrefs.saveResult(applicationContext, displayText)
            DutyWidgetProvider.updateAllWidgets(applicationContext)
            Result.success()
        } catch (e: Exception) {
            // Ağ hatası durumunda daha önce bugüne ait veri yoksa bilgi göster
            val current = DutyPrefs.getDisplayText(applicationContext)
            if (current == "Yükleniyor..." || current == "Güncelleniyor...") {
                DutyPrefs.saveResult(applicationContext, "Bağlantı bekleniyor...")
                DutyWidgetProvider.updateAllWidgets(applicationContext)
            }
            Result.retry()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "cagri_duty_periodic_refresh"
        private const val IMMEDIATE_WORK_NAME = "cagri_duty_immediate_refresh"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<DutyRefreshWorker>(
                3, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }

        fun enqueueImmediate(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<DutyRefreshWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
