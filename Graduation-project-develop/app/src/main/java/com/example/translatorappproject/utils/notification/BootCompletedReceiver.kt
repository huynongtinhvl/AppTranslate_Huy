package com.example.translatorappproject.utils.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.translatorappproject.data.local.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                AppDatabase.getInstance(context)
                    .checklistDao()
                    .getTasksWithReminder()
                    .filter { (it.dueDateTime ?: 0L) > now }
                    .forEach { task ->
                        ChecklistNotificationManager.scheduleAlarm(
                            context, task.id, task.title, task.dueDateTime!!
                        )
                    }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
