package com.example.translatorappproject.utils.manager

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

fun Context.isMicPermissionGranted(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
}

fun Activity.shouldShowMicPermissionRationale(): Boolean {
    return ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)
}

fun Activity.isMicPermissionPermanentlyDenied(hasRequestedBefore: Boolean): Boolean {
    if (isMicPermissionGranted()) return false
    if (!hasRequestedBefore) return false
    return !shouldShowMicPermissionRationale()
}

fun Activity.getMicPermissionState(hasRequestedBefore: Boolean): PermissionState {
    return when {
        isMicPermissionGranted() -> PermissionState.GRANTED
        isMicPermissionPermanentlyDenied(hasRequestedBefore) -> PermissionState.PERMANENTLY_DENIED
        else -> PermissionState.CAN_REQUEST
    }
}

fun Context.isCameraPermissionGranted(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

fun Activity.shouldShowCameraPermissionRationale(): Boolean {
    return ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)
}

fun Activity.isCameraPermissionPermanentlyDenied(hasRequestedBefore: Boolean): Boolean {
    if (isCameraPermissionGranted()) return false
    if (!hasRequestedBefore) return false
    return !shouldShowCameraPermissionRationale()
}

fun Activity.getCameraPermissionState(hasRequestedBefore: Boolean): PermissionState {
    return when {
        isCameraPermissionGranted() -> PermissionState.GRANTED
        isCameraPermissionPermanentlyDenied(hasRequestedBefore) -> PermissionState.PERMANENTLY_DENIED
        else -> PermissionState.CAN_REQUEST
    }
}

fun Context.isNotificationPermissionGranted(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true // < API 33 auto-granted
    }
}

fun Activity.shouldShowNotificationPermissionRationale(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)
    } else false
}

fun Activity.isNotificationPermissionPermanentlyDenied(hasRequestedBefore: Boolean): Boolean {
    if (isNotificationPermissionGranted()) return false
    if (!hasRequestedBefore) return false
    return !shouldShowNotificationPermissionRationale()
}

fun Activity.getNotificationPermissionState(hasRequestedBefore: Boolean): PermissionState {
    return when {
        isNotificationPermissionGranted() -> PermissionState.GRANTED
        isNotificationPermissionPermanentlyDenied(hasRequestedBefore) -> PermissionState.PERMANENTLY_DENIED
        else -> PermissionState.CAN_REQUEST
    }
}

// API 33+: READ_MEDIA_IMAGES, dưới: READ_EXTERNAL_STORAGE
val galleryPermission: String
    get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }


const val writePermission: String = Manifest.permission.WRITE_EXTERNAL_STORAGE

fun Context.isWritePermissionGranted(): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
}

fun Context.isGalleryPermissionGranted(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        galleryPermission
    ) == PackageManager.PERMISSION_GRANTED
}

fun Activity.shouldShowWritePermissionRationale(): Boolean {
    return ActivityCompat.shouldShowRequestPermissionRationale(this, writePermission)
}
fun Activity.shouldShowGalleryPermissionRationale(): Boolean {
    return ActivityCompat.shouldShowRequestPermissionRationale(this, galleryPermission)
}

fun Activity.isWritePermissionPermanentlyDenied(hasRequestedBefore: Boolean): Boolean {
    if (isWritePermissionGranted()) return false
    if (!hasRequestedBefore) return false
    return !shouldShowWritePermissionRationale()
}
fun Activity.isGalleryPermissionPermanentlyDenied(hasRequestedBefore: Boolean): Boolean {
    if (isGalleryPermissionGranted()) return false
    if (!hasRequestedBefore) return false
    return !shouldShowGalleryPermissionRationale()
}

fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}

enum class PermissionState {
    GRANTED,
    CAN_REQUEST,
    PERMANENTLY_DENIED
}

fun Activity.getWritePermissionState(hasRequestedBefore: Boolean): PermissionState {
    return when {
        isWritePermissionGranted() -> PermissionState.GRANTED
        isWritePermissionPermanentlyDenied(hasRequestedBefore) -> PermissionState.PERMANENTLY_DENIED
        else -> PermissionState.CAN_REQUEST
    }
}
fun Activity.getGalleryPermissionState(hasRequestedBefore: Boolean): PermissionState {
    return when {
        isGalleryPermissionGranted() -> PermissionState.GRANTED
        isGalleryPermissionPermanentlyDenied(hasRequestedBefore) -> PermissionState.PERMANENTLY_DENIED
        else -> PermissionState.CAN_REQUEST
    }
}
