package com.example.translatorappproject.service.firebase.message

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.activity.main.AIP885AIPhotoVideoMakerMainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.concurrent.TimeUnit

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i("config_for_tester", "Firebase token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val notification = message.notification

        val title = notification?.title ?: return
        val body = notification.body ?: return
        val imageUrl = notification.imageUrl?.toString()

        val notificationId = System.currentTimeMillis().toInt()

        showNotification(notificationId, title, body)

        if (imageUrl != null) {
            enqueueImageWorker(notificationId, title, body, imageUrl)
        }
    }

    private fun showNotification(notificationId: Int, title: String, body: String) {
        val channelId = getString(R.string.fcm_notification_channel)

        val intent = Intent(applicationContext, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_app)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            applicationContext.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }

    private fun enqueueImageWorker(
        notificationId: Int,
        title: String,
        body: String,
        imageUrl: String
    ) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val inputData = workDataOf(
            NotificationImageWorker.KEY_NOTIFICATION_ID to notificationId,
            NotificationImageWorker.KEY_TITLE to title,
            NotificationImageWorker.KEY_BODY to body,
            NotificationImageWorker.KEY_IMAGE_URL to imageUrl
        )

        val workRequest = OneTimeWorkRequestBuilder<NotificationImageWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10, TimeUnit.SECONDS
            )
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(applicationContext).enqueue(workRequest)
    }
}