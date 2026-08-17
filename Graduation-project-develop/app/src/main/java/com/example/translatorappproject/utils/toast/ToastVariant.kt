package com.example.translatorappproject.utils.toast

import androidx.compose.ui.graphics.Color
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.toastError
import com.example.translatorappproject.presentation.theme.toastInfo
import com.example.translatorappproject.presentation.theme.toastLoading
import com.example.translatorappproject.presentation.theme.toastMainErrorColor
import com.example.translatorappproject.presentation.theme.toastMainSuccessColor
import com.example.translatorappproject.presentation.theme.toastSuccess
import com.example.translatorappproject.presentation.theme.toastWarning

/**
 * Toast variants with associated styling.
 * Each variant has an icon and background color.
 */
enum class ToastVariant(
    val iconRes: Int?,
    val bgColor: Color,
    val mainBgColor: Color? = null
) {
    SUCCESS(
        iconRes = R.drawable.ic_toast_success,
        bgColor = toastSuccess,
        mainBgColor = toastMainSuccessColor
    ),
    FAILURE(
        iconRes = R.drawable.ic_toast_error,
        bgColor = toastError,
        mainBgColor = toastMainErrorColor
    ),
    INFO(
        iconRes = R.drawable.ic_toast_notification,
        bgColor = toastInfo
    ),
    WARNING(
        iconRes = R.drawable.ic_toast_warning,
        bgColor = toastWarning
    ),
    LOADING(
        iconRes = null,
        bgColor = toastLoading
    )
}
