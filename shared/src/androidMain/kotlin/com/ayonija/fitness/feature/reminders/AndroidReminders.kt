package com.ayonija.fitness.feature.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

private var appContext: Context? = null
private var permissionRequester: (() -> Unit)? = null

private const val WORK_TAG = "fitmate_reminder"
private const val CHANNEL_ID = "fitmate_reminders"

/** Call once from MainActivity. [requestPermission] should show the Android 13+ notification permission dialog. */
fun initAndroidReminders(context: Context, requestPermission: () -> Unit) {
    appContext = context.applicationContext
    permissionRequester = requestPermission
}

actual fun createReminderScheduler(): ReminderScheduler = AndroidReminderScheduler()

private class AndroidReminderScheduler : ReminderScheduler {
    override fun schedule(reminders: List<Reminder>) {
        val context = appContext ?: return
        val work = WorkManager.getInstance(context)
        work.cancelAllWorkByTag(WORK_TAG)
        reminders.forEach { r ->
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(millisUntil(r.hour, r.minute), TimeUnit.MILLISECONDS)
                .setInputData(Data.Builder().putString("id", r.id).putString("title", r.title).putString("message", r.message).build())
                .addTag(WORK_TAG)
                .build()
            work.enqueueUniquePeriodicWork(r.id, ExistingPeriodicWorkPolicy.REPLACE, request)
        }
    }

    override fun requestPermission() {
        val context = appContext ?: return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionRequester?.invoke()
        }
    }

    /** Milliseconds from now until the next [hour]:[minute] (tomorrow if it has passed today). */
    private fun millisUntil(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis - now.timeInMillis
    }
}

class ReminderWorker(private val context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return Result.success() // user denied: stay quiet, try again tomorrow
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val id = inputData.getString("id").orEmpty()
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pending = launch?.let {
            android.app.PendingIntent.getActivity(context, id.hashCode(), it, android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(context.applicationInfo.icon)
            .setContentTitle(inputData.getString("title"))
            .setContentText(inputData.getString("message"))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        try {
            manager.notify(id.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission was revoked between the check and now. Nothing to do.
        }
        return Result.success()
    }
}
