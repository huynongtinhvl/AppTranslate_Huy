package com.example.translatorappproject.presentation.activity.main

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import com.example.translatorappproject.presentation.navigation.AppNavGraph
import com.example.translatorappproject.presentation.theme.AppTheme
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.EXTRA_NAVIGATE_TO
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.NAVIGATE_TO_CHECKLIST

class AIP885AIPhotoVideoMakerMainActivity : FragmentActivity() {

    private var deepLinkTarget by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deepLinkTarget = intent.getStringExtra(EXTRA_NAVIGATE_TO)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.navigationBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            AppTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavGraph(deepLinkTarget = deepLinkTarget)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkTarget = intent.getStringExtra(EXTRA_NAVIGATE_TO)
    }
}
