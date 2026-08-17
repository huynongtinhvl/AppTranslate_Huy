package com.example.translatorappproject.presentation.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun SetDarkStatusBarIcons(
    darkIcons: Boolean
) {
    val view = LocalView.current
    val context = view.context
    val activity = context as? Activity ?: return

    SideEffect {
        WindowCompat
            .getInsetsController(activity.window, view)
            .isAppearanceLightStatusBars = darkIcons
    }
}