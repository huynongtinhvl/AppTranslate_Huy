package com.example.translatorappproject.presentation.navigation.decorators

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntryDecorator
import com.example.translatorappproject.presentation.components.SetDarkStatusBarIcons
import com.example.translatorappproject.utils.config.MetaDataNavEntryKey

@OptIn(ExperimentalLayoutApi::class)
class SafePaddingDecorator <T : Any> : NavEntryDecorator<T>(
    decorate = { entry ->
        val isFullScreen = entry.metadata[MetaDataNavEntryKey.FULLSCREEN_KEY] as? Boolean ?: true
        val isDarKIconStatusBar = entry.metadata[MetaDataNavEntryKey.DARK_ICON_STATUS_KEY] as? Boolean ?: false
        SetDarkStatusBarIcons(isDarKIconStatusBar)
        val isSafePadding = !isFullScreen

        if (isSafePadding) {
            Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(insets = WindowInsets.statusBarsIgnoringVisibility)) {
                entry.Content()
            }
        }else {
            entry.Content()
        }
    }
)
