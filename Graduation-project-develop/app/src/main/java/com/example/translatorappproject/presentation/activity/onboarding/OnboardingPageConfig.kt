package com.example.translatorappproject.presentation.activity.onboarding

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OnboardingPageConfig(
    val title: String = "",
    val description: String = "",
    @SerialName("image_url") val imageUrl: String = "",
)
