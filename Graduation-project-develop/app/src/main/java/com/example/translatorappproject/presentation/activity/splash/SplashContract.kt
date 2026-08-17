package com.example.translatorappproject.presentation.activity.splash

import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState
import com.google.android.gms.ads.nativead.NativeAd

object SplashContract {

    enum class Phase {
        LoadingNative,
        ShowingNative,
        LoadingInter,
        ShowingInter
    }

    data class State(
        val phase: Phase = Phase.LoadingNative,
        val nativeAd: NativeAd? = null,
        /** Ad-free (sub) user — hide the native ad area + its shimmer entirely. */
        val isSubUser: Boolean = false,
        /** False until sub status is read from DataStore; gates the native area to avoid a shimmer flash. */
        val subResolved: Boolean = false
    ) : UiState

    sealed interface Event : UiEvent

    sealed interface Effect : UiEffect {
        data object NavigateToMain : Effect
        data object NavigateToOnboarding : Effect
    }
}
