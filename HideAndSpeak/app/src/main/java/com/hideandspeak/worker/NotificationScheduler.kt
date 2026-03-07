package com.hideandspeak.worker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationScheduler {

    fun scheduleDailyNotification(
        context: Context, 
        hour: Int, 
        minute: Int,
        policy: ExistingWorkPolicy = ExistingWorkPolicy.REPLACE,
        isFromWorker: Boolean = false
    ) {
        val delayMillis = calculateDelayMillis(hour, minute, isFromWorker)

        val workRequest = OneTimeWorkRequestBuilder<DailyVerseWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "DailyVerseWork",
            policy,
            workRequest
        )
    }

    private fun calculateDelayMillis(targetHour: Int, targetMinute: Int, isFromWorker: Boolean): Long {
        val now = Calendar.getInstance()
        
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, targetHour)
            set(Calendar.MINUTE, targetMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If the target time has already passed today, or this is being scheduled by the worker itself, schedule for tomorrow
        if (target.before(now) || isFromWorker) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        return target.timeInMillis - now.timeInMillis
    }
}
