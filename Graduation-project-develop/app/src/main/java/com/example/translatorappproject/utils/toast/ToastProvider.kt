package com.example.translatorappproject.utils.toast

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

val LocalToastController: ProvidableCompositionLocal<ToastController> =
    compositionLocalOf {
        error(
            "No ToastController provided! " +
                "Make sure to provide LocalToastController in CompositionLocalProvider"
        )
    }

@Composable
fun BoxScope.AppToastHost(
    modifier: Modifier = Modifier
) {
    val toastController = LocalToastController.current

    // loading toast (persistent)
    AnimatedToast(
        toastData = toastController.loadingToast,
        onDismiss = { toastController.dismissLoading() },
        modifier = modifier
            .align(Alignment.TopCenter)
            .padding(top = 12.dp)
    )

    // regular toast — nếu cả 2 visible thì đẩy xuống
    val topPadding = if (toastController.loadingToast != null) 68.dp else 12.dp
    AnimatedToast(
        toastData = toastController.currentToast,
        onDismiss = { toastController.dismiss() },
        modifier = modifier
            .align(Alignment.TopCenter)
            .padding(top = topPadding)
    )
}
