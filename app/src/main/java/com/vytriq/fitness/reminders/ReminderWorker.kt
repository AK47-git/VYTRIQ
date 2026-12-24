package com.vytriq.fitness.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

const val REMINDER_CHANNEL_ID = "vytriq_reminders"
const val REMINDER_TAG = "vytriq_reminder"

/** Posts one reminder notification. Scheduled by [ReminderScheduler]. */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    @SuppressLint("MissingPermission")
    override fun doWork(): Result {
        val ctx = applicationContext
        val id = inputData.getInt(KEY_ID, 0)
        val title = inputData.getString(KEY_TITLE) ?: "VYTRIQ"
        val body = inputData.getString(KEY_BODY) ?: ""

        // Android 13+ needs the runtime POST_NOTIFICATIONS grant; without it there is nothing to show.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        ReminderScheduler.ensureChannel(ctx)
        val notification = NotificationCompat.Builder(ctx, REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(id, notification)
        return Result.success()
    }

    companion object {
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
    }
}

/** Schedules daily and weekly reminders with WorkManager (unique work per key, replaced on change). */
object ReminderScheduler {

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(REMINDER_CHANNEL_ID, "VYTRIQ reminders", NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun scheduleDaily(context: Context, id: Int, key: String, title: String, body: String, time: LocalTime) {
        ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntil(time, null))
            .setInputData(workDataOf(ReminderWorker.KEY_ID to id, ReminderWorker.KEY_TITLE to title, ReminderWorker.KEY_BODY to body))
            .addTag(REMINDER_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("reminder_$key", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun scheduleWeekly(context: Context, id: Int, key: String, title: String, body: String, day: DayOfWeek, time: LocalTime) {
        ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(delayUntil(time, day))
            .setInputData(workDataOf(ReminderWorker.KEY_ID to id, ReminderWorker.KEY_TITLE to title, ReminderWorker.KEY_BODY to body))
            .addTag(REMINDER_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("reminder_$key", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(REMINDER_TAG)
    }

    /** Time from now until the next occurrence of [time] (on [day] when weekly). */
    private fun delayUntil(time: LocalTime, day: DayOfWeek?): Duration {
        val now = LocalDateTime.now()
        var next = LocalDate.now().atTime(time)
        if (day != null) next = next.with(TemporalAdjusters.nextOrSame(day))
        if (!next.isAfter(now)) next = if (day != null) next.plusWeeks(1) else next.plusDays(1)
        return Duration.between(now, next)
    }
}
