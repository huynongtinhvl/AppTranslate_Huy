package com.example.translatorappproject.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Destination : NavKey {

    @Serializable
    data object Home : Destination

    @Serializable
    data class CameraPreview(val imageUri: String) : Destination

    @Serializable
    data object Checklist : Destination
}
