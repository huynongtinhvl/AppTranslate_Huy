package com.example.translatorappproject.service.firebase.message

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import coil3.BitmapImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.maxBitmapSize
import coil3.size.Size
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.activity.main.AIP885AIPhotoVideoMakerMainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class NotificationImageWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, 0)
        val title = inputData.getString(KEY_TITLE) ?: return Result.failure()
        val body = inputData.getString(KEY_BODY) ?: return Result.failure()
        val imageUrl = inputData.getString(KEY_IMAGE_URL) ?: return Result.failure()

        val bitmap = loadBitmapSuspend(imageUrl) ?: return if (runAttemptCount == 0) {
            Result.retry()
        } else {
            Result.failure()
        }

        showNotificationWithImage(notificationId, title, body, bitmap)

        return Result.success()
    }

    private suspend fun loadBitmapSuspend(url: String): Bitmap? = withTimeoutOrNull(10_000) {
        withContext(Dispatchers.IO) {
            runCatching {
                val result = applicationContext.imageLoader.execute(
                    ImageRequest.Builder(applicationContext)
                        .data(url)
                        .allowHardware(false)
                        .maxBitmapSize(Size(1024, 1024))
                        .build()
                )

                (result.image as? BitmapImage)?.bitmap
            }.getOrNull()
        }
    }

    private fun showNotificationWithImage(
        notificationId: Int,
        title: String,
        body: String,
        bitmap: Bitmap
    ) {
        val channelId = applicationContext.getString(R.string.fcm_notification_channel)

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
            .setLargeIcon(bitmap)
            .setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(bitmap)
                    .bigLargeIcon(null as Bitmap?)
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }

    companion object {
        const val KEY_NOTIFICATION_ID = "notification_id"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val KEY_IMAGE_URL = "image_url"
    }
}
