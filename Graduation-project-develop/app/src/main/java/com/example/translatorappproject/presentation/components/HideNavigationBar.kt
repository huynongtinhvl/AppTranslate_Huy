package com.example.translatorappproject.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.skydoves.compose.stability.runtime.TraceRecomposition

@TraceRecomposition
@Composable
fun HideSystemBarsInDialog(
    hideNavigation: Boolean = true,
    behavior: Int = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
) {
    val view = LocalView.current

    DisposableEffect(view) {
        val window = (view.parent as? DialogWindowProvider)?.window

        window?.let {
            WindowCompat.setDecorFitsSystemWindows(it, false)

            WindowInsetsControllerCompat(it, it.decorView).apply {
                if (hideNavigation) {
                    hide(WindowInsetsCompat.Type.navigationBars())
                }
                systemBarsBehavior = behavior
            }
        }

        onDispose {

        }
    }
}
