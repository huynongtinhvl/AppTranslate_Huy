package com.example.translatorappproject.utils.ext

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.activity.main.AIP885AIPhotoVideoMakerMainActivity

private const val EXIT_NOTIFICATION_ID = 1001

fun Context.sendExitNotification(
    title: String,
    message: String
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
    }

    val intent = Intent(this, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val pendingIntent = PendingIntent.getActivity(
        this,
        0,
        intent,
        PendingIntent.FLAG_IMMUTABLE
    )
    val channelId = getString(R.string.exit_notification_channel_id)

    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        NotificationCompat.Builder(this, channelId)
    } else {
        NotificationCompat.Builder(this) // Android < 8 khÃƒÂ´ng cÃ¡ÂºÂ§n channelId
    }
    val notification = builder
        .setSmallIcon(R.drawable.ic_app)
        .setContentTitle(title)
        .setContentText(message)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()

    NotificationManagerCompat.from(this)
        .notify(EXIT_NOTIFICATION_ID, notification)
}
