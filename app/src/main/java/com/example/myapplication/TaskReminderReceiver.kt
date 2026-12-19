package com.example.myapplication

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * TaskReminderReceiver: BroadcastReceiver that triggers an hourly reminder notification
 * for any incomplete tasks across the user's task lists.
 */
class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val notificationsEnabled = prefs.getBoolean("notifications_enabled", true)
        if (!notificationsEnabled) {
            Toast.makeText(context, "Notifications are disabled in preferences.", Toast.LENGTH_SHORT).show()
            return
        }

        createNotificationChannel(context)

        val listsPrefs = context.getSharedPreferences("task_lists_pref", Context.MODE_PRIVATE)
        val lists = listsPrefs.getString("lists_set", "Personal|Work")
            ?.split("|")
            ?.filter { it.isNotBlank() } ?: listOf("Personal", "Work")

        var totalIncomplete = 0
        for (listName in lists) {
            val tasks = TaskStorage.loadTasksForList(context, listName)
            totalIncomplete += tasks.count { it.getStatus() == 0 }
        }

        val message = if (totalIncomplete > 0) {
            "You have $totalIncomplete incomplete task(s) waiting for you!"
        } else {
            "All tasks complete! Great job staying productive."
        }

        val builder = NotificationCompat.Builder(context, "task_channel_id")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Task Reminder")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                notify(2001, builder.build())
                Toast.makeText(context, "Reminder notification sent!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Notification permission not granted.", Toast.LENGTH_SHORT).show()
            }
        }

        // Reschedule next hour
        scheduleHourlyReminder(context)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Task Tracker Reminders"
            val descriptionText = "Notifications for task reminders and updates"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("task_channel_id", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        fun scheduleHourlyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, TaskReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val intervalMillis = 60 * 60 * 1000L // 1 hour
            val triggerTime = System.currentTimeMillis() + intervalMillis

            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } catch (_: SecurityException) {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        }
    }
}
