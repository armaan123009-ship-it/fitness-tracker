package com.example.platform

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

private const val CHANNEL_ID = "vektor_run_reminders"
private const val EXTRA_TITLE = "extra_title"
private const val EXTRA_BODY = "extra_body"
private const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

object RunReminderScheduler {

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        triggerAtMillis: Long
    ): Boolean {
        return try {
            ensureChannel(context)
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
            val intent = Intent(context, RunReminderReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_NOTIFICATION_ID, requestCode)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val safeTime = maxOf(triggerAtMillis, System.currentTimeMillis() + 5_000L)
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTime, pendingIntent)
            true
        } catch (_: Exception) {
            false
        }
    }
}

class RunReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        RunReminderScheduler.ensureChannel(context)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Vektor Training Reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "Time to hit your scheduled session."
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(contentPending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(notifId, notification)
    }
}
