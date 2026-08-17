package com.example.translatorappproject.utils.manager

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaScannerConnection
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class AppDownloadManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _downloadingUrls = MutableStateFlow<Set<String>>(emptySet())
    val downloadingUrls: StateFlow<Set<String>> = _downloadingUrls.asStateFlow()

    private val _downloadEvents = MutableSharedFlow<DownloadEvent>(extraBufferCapacity = 10)
    val downloadEvents: SharedFlow<DownloadEvent> = _downloadEvents.asSharedFlow()

    private val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    private val downloadIdMap = mutableMapOf<Long, String>() // map downloadId → url

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) ?: return
            val url = downloadIdMap.remove(id) ?: return

            _downloadingUrls.update { it - url }

            scope.launch {
                val query = DownloadManager.Query().setFilterById(id)
                val cursor = downloadManager.query(query)
                cursor.use {
                    if (it.moveToFirst()) {
                        val status =
                            it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                        when (status) {
                            DownloadManager.STATUS_SUCCESSFUL -> {
                                _downloadEvents.tryEmit(DownloadEvent.Success(url))
                            }

                            DownloadManager.STATUS_FAILED -> {
                                _downloadEvents.tryEmit(DownloadEvent.Failure(url))
                            }
                        }
                    }
                }
            }
        }
    }

    init {
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    private fun generateUniqueFileName(baseName: String): String {
        val timestamp = System.currentTimeMillis()
        val dotIndex = baseName.lastIndexOf('.')
        return if (dotIndex != -1) {
            val nameWithoutExt = baseName.substring(0, dotIndex)
            val extension = baseName.substring(dotIndex)
            "${nameWithoutExt}_$timestamp$extension"
        } else {
            "${baseName}_$timestamp"
        }
    }

    fun download(url: String, fileName: String? = null) {
        if (_downloadingUrls.value.contains(url)) return

        val baseName = fileName ?: url.substringAfterLast('/')
        val name = generateUniqueFileName(baseName)

        if (url.startsWith("http://") || url.startsWith("https://")) {
            downloadFromNetwork(url, name)
        } else {
            // file local → copy sang Downloads
            copyLocalFileToDownloads(url, name)
        }
    }

    private fun downloadFromNetwork(url: String, name: String) {
        val request = DownloadManager.Request(url.toUri())
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)

        val downloadId = downloadManager.enqueue(request)
        downloadIdMap[downloadId] = url

        _downloadingUrls.update { it + url }
    }

    private fun copyLocalFileToDownloads(filePath: String, fileName: String) {
        _downloadingUrls.update { it + filePath }

        scope.launch {
            try {
                val sourceFile = File(filePath)
                if (!sourceFile.exists()) {
                    _downloadingUrls.update { it - filePath }
                    _downloadEvents.emit(DownloadEvent.Failure(filePath))
                    return@launch
                }

                val downloadsDir =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val destFile = File(downloadsDir, fileName)

                sourceFile.copyTo(destFile, overwrite = false)
                // trigger media scanner để file hiện trong gallery
                MediaScannerConnection.scanFile(context, arrayOf(destFile.absolutePath), null, null)

                _downloadingUrls.update { it - filePath }
                _downloadEvents.emit(DownloadEvent.Success(filePath))
            } catch (e: Exception) {
                _downloadingUrls.update { it - filePath }
                _downloadEvents.emit(DownloadEvent.Failure(filePath))
            }
        }
    }

    fun cancel(url: String) {
        val entry = downloadIdMap.entries.find { it.value == url } ?: return
        downloadManager.remove(entry.key)
        downloadIdMap.remove(entry.key)
        _downloadingUrls.update { it - url }
        _downloadEvents.tryEmit(DownloadEvent.Cancel(url))
    }

    fun release() {
        context.unregisterReceiver(receiver)
    }

    sealed class DownloadEvent {
        data class Success(val url: String) : DownloadEvent()
        data class Failure(val url: String) : DownloadEvent()
        data class Cancel(val url: String) : DownloadEvent()
    }

    companion object {
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var INSTANCE: AppDownloadManager? = null

        fun init(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        INSTANCE = AppDownloadManager(context.applicationContext)
                    }
                }
            }
        }

        fun getInstance(): AppDownloadManager =
            INSTANCE
                ?: throw IllegalStateException("AppDownloadManager is not initialized. Call init() first.")
    }
}