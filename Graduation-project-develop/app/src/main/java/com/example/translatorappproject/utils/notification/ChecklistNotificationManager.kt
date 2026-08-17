package com.example.translatorappproject.utils.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.activity.main.AIP885AIPhotoVideoMakerMainActivity

object ChecklistNotificationManager {

    const val CHANNEL_ID = "checklist_reminders"
    const val ACTION_MARK_DONE = "com.example.translatorappproject.ACTION_CHECKLIST_DONE"
    const val ACTION_SNOOZE = "com.example.translatorappproject.ACTION_CHECKLIST_SNOOZE"
    const val EXTRA_TASK_ID = "task_id"
    const val EXTRA_TASK_TITLE = "task_title"
    const val EXTRA_NAVIGATE_TO = "navigate_to"
    const val NAVIGATE_TO_CHECKLIST = "checklist"

    private const val TAG = "trunghd"

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Task Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for your checklist task reminders"
            enableVibration(true)
        }
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(channel)
        Log.d(TAG, "📢 Notification channel created/ensured: $CHANNEL_ID")
    }

    fun scheduleAlarm(context: Context, taskId: Long, taskTitle: String, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val diffMs = triggerAtMillis - System.currentTimeMillis()
        Log.d(TAG, "⏰ scheduleAlarm() | taskId=$taskId | title=$taskTitle | triggerAt=$triggerAtMillis | now=${System.currentTimeMillis()} | diffMs=$diffMs")

        val alarmIntent = Intent(context, ChecklistAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
        }
        val alarmPendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // tap clock icon → deep link vào checklist
        val showIntent = Intent(context, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_TO, NAVIGATE_TO_CHECKLIST)
        }
        val showPendingIntent = PendingIntent.getActivity(
            context,
            (taskId * 100).toInt(),
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // setAlarmClock: reliable nhất, bypass Doze, k cần SCHEDULE_EXACT_ALARM
        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent)
        alarmManager.setAlarmClock(alarmClockInfo, alarmPendingIntent)
        Log.d(TAG, "✅ Alarm set via setAlarmClock() | taskId=$taskId | fires in ${diffMs}ms (~${diffMs / 1000}s)")
    }

    fun cancelAlarm(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ChecklistAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            Log.d(TAG, "🗑️ Alarm cancelled | taskId=$taskId")
        } else {
            Log.d(TAG, "🗑️ cancelAlarm: no pending intent found for taskId=$taskId (already cancelled or never set)")
        }
    }

    fun showNotification(context: Context, taskId: Long, taskTitle: String) {
        Log.d(TAG, "📲 showNotification() called | taskId=$taskId | title=$taskTitle")

        val nm = context.getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = nm.areNotificationsEnabled()
            Log.d(TAG, "📲 areNotificationsEnabled=$granted")
            if (!granted) {
                Log.e(TAG, "❌ Notifications disabled — cannot show notification for taskId=$taskId")
                return
            }
        }

        val openIntent = Intent(context, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_TO, NAVIGATE_TO_CHECKLIST)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context, taskId.toInt(), openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = Intent(context, ChecklistAlarmReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context, (taskId * 10 + 1).toInt(), doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ChecklistAlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, (taskId * 10 + 2).toInt(), snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app)
            .setContentTitle("⏰ Time to work!")
            .setContentText(taskTitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(taskTitle))
            .setColor(0xFF003366.toInt())
            .setContentIntent(openPendingIntent)
            .setAutoCancel(false)   // k dismiss khi tap, phải dùng action btn
            .setOngoing(true)       // pin, k swipe dc
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "✓ Mark Done", donePendingIntent)
            .addAction(0, "⏰ Snooze 15m", snoozePendingIntent)
            .build()

        nm.notify(taskId.toInt(), notification)
        Log.d(TAG, "✅ Notification posted | notificationId=${taskId.toInt()}")
    }
}
