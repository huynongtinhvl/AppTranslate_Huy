package com.example.translatorappproject

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.translatorappproject.di.appModules
import com.example.translatorappproject.utils.manager.AppDownloadManager
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level


class AIPhotoVideoMakerApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        instance = this
        observeAppLifecycle()
        initKoin()
        createNotificationChannel()

        // init nặng off main thread, tránh ANR
        appScope.launch {
            FirebaseApp.initializeApp(this@AIPhotoVideoMakerApplication)
            AppDownloadManager.init(this@AIPhotoVideoMakerApplication)
            MobileAds.initialize(this@AIPhotoVideoMakerApplication) {}
        }
    }

    private fun initKoin() {
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@AIPhotoVideoMakerApplication)
            modules(appModules)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            val exitChannel = NotificationChannel(
                getString(R.string.exit_notification_channel_id),
                getString(R.string.exit_notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(exitChannel)
            val fcmChannel = NotificationChannel(
                getString(R.string.fcm_notification_channel),
                getString(R.string.fcm_notification_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(fcmChannel)
        }
    }

    private fun observeAppLifecycle() {
        ProcessLifecycleOwner.get()
            .lifecycle
            .addObserver(
                object : DefaultLifecycleObserver {
                    override fun onStop(owner: LifecycleOwner) {
                        super.onStop(owner)
                        stopCallback?.invoke()
                    }
                }
            )
    }

    companion object {
        lateinit var instance: AIPhotoVideoMakerApplication
            private set
        var stopCallback: (() -> Unit)? = null
    }
}
