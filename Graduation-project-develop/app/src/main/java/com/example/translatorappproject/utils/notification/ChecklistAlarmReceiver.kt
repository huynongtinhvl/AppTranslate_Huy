package com.example.translatorappproject.utils.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.translatorappproject.data.local.database.AppDatabase
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.ACTION_MARK_DONE
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.ACTION_SNOOZE
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.EXTRA_TASK_ID
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.EXTRA_TASK_TITLE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChecklistAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("trunghd", "🔔 AlarmReceiver.onReceive() called | action=${intent.action}")

        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE)

        Log.d("trunghd", "🔔 AlarmReceiver extras | taskId=$taskId | taskTitle=$taskTitle")

        if (taskTitle == null) {
            Log.e("trunghd", "❌ AlarmReceiver: taskTitle is null → abort")
            return
        }
        if (taskId == -1L) {
            Log.e("trunghd", "❌ AlarmReceiver: taskId=-1 → abort")
            return
        }

        when (intent.action) {
            ACTION_MARK_DONE -> {
                Log.d("trunghd", "✅ AlarmReceiver: action=MARK_DONE | taskId=$taskId")
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        AppDatabase.getInstance(context).checklistDao().toggleComplete(taskId, true)
                        val nm = context.getSystemService(NotificationManager::class.java)
                        nm.cancel(taskId.toInt())
                        Log.d("trunghd", "✅ AlarmReceiver: task $taskId marked done, notification cancelled")
                    } catch (e: Exception) {
                        Log.e("trunghd", "❌ AlarmReceiver: MARK_DONE failed", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ACTION_SNOOZE -> {
                Log.d("trunghd", "⏰ AlarmReceiver: action=SNOOZE | taskId=$taskId")
                val nm = context.getSystemService(NotificationManager::class.java)
                nm.cancel(taskId.toInt())
                val snoozeTime = System.currentTimeMillis() + 15 * 60 * 1000L
                ChecklistNotificationManager.scheduleAlarm(context, taskId, taskTitle, snoozeTime)
                Log.d("trunghd", "⏰ AlarmReceiver: snoozed 15min for taskId=$taskId")
            }
            else -> {
                Log.d("trunghd", "🔔 AlarmReceiver: action=null (alarm fired) → showing notification | taskId=$taskId title=$taskTitle")
                ChecklistNotificationManager.createNotificationChannel(context)
                ChecklistNotificationManager.showNotification(context, taskId, taskTitle)
            }
        }
    }
}
