package com.example.translatorappproject.utils.toast

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

sealed interface ToastMessage {
    data class Text(val value: String) : ToastMessage
    data class Resource(val value: Int) : ToastMessage
}

data class ToastData(
    val message: ToastMessage,
    val variant: ToastVariant = ToastVariant.INFO,
    val duration: Long = 2000L
)

@Stable
class ToastController {
    var currentToast: ToastData? by mutableStateOf(null)
        private set

    // loading toast riêng, k bị replace bởi toast thường
    var loadingToast: ToastData? by mutableStateOf(null)
        private set

    fun showToast(
        message: String,
        variant: ToastVariant = ToastVariant.INFO,
        duration: Long = 2000L
    ) {
        if (variant == ToastVariant.LOADING) {
            loadingToast = ToastData(ToastMessage.Text(message), variant)
        } else {
            currentToast = ToastData(ToastMessage.Text(message), variant, duration)
        }
    }

    fun showToast(
        @StringRes message: Int,
        variant: ToastVariant = ToastVariant.INFO,
        duration: Long = 2000L
    ) {
        if (variant == ToastVariant.LOADING) {
            loadingToast = ToastData(ToastMessage.Resource(message), variant)
        } else {
            currentToast = ToastData(ToastMessage.Resource(message), variant, duration)
        }
    }

    fun showLoading(message: String) {
        loadingToast = ToastData(ToastMessage.Text(message), ToastVariant.LOADING)
    }

    fun showLoading(@StringRes message: Int) {
        loadingToast = ToastData(ToastMessage.Resource(message), ToastVariant.LOADING)
    }

    fun dismissLoading() {
        loadingToast = null
    }

    fun dismiss() {
        currentToast = null
    }
}

@Composable
fun rememberToastController(): ToastController {
    return remember { ToastController() }
}
