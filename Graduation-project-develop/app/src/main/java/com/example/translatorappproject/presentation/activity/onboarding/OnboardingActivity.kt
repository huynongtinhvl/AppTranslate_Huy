package com.example.translatorappproject.presentation.activity.onboarding

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.example.translatorappproject.presentation.activity.main.AIP885AIPhotoVideoMakerMainActivity
import com.example.translatorappproject.presentation.theme.AppTheme

class OnboardingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            AppTheme {
                OnboardingScreen(
                    onNavigateToMain = ::navigateToMain
                )
            }
        }
    }

    private fun navigateToMain() {
        startActivity(
            Intent(this, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
