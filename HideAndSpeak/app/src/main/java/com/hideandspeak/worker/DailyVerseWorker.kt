package com.hideandspeak.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hideandspeak.MainActivity
import com.hideandspeak.R
import com.hideandspeak.data.AppDatabase
import com.hideandspeak.data.SettingsRepository
import kotlinx.coroutines.flow.first

class DailyVerseWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.verseDao()
        
        val validVerses = dao.getVersesWithDailyNotificationEnabled()
        if (validVerses.isNotEmpty()) {
            val randomVerse = validVerses.random()
            sendNotification(randomVerse.reference, randomVerse.text)
        }
        
        // Schedule the next occurrence
        val repo = SettingsRepository(applicationContext)
        val h = repo.notificationHourFlow.first()
        val m = repo.notificationMinuteFlow.first()
        NotificationScheduler.scheduleDailyNotification(applicationContext, h, m)
        
        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "daily_verse_channel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Bible Verse",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        // Ensure we have a valid icon (mipmap might throw an exception on some older devices, but it's okay for now on >API 26)
        val iconResId = R.mipmap.ic_launcher_round
        
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(iconResId)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
