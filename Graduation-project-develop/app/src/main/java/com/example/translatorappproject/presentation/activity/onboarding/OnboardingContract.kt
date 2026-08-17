package com.example.translatorappproject.presentation.activity.onboarding

import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState
import com.google.android.gms.ads.nativead.NativeAd

object OnboardingContract {

    data class State(
        val currentPage: Int = 0,
        val showSkip: Boolean = false,
        val pages: List<OnboardingPageConfig> = emptyList(),
        val smallNativeAd: NativeAd? = null,
        val isSmallAdLoading: Boolean = true,
        val fullNativeAd: NativeAd? = null,
        val isFullAdLoading: Boolean = true,
    ) : UiState

    sealed interface Event : UiEvent {
        data object NextPage : Event
        data object Skip : Event
        data object GetStarted : Event
    }

    sealed interface Effect : UiEffect {
        data object NavigateToMain : Effect
    }
}
