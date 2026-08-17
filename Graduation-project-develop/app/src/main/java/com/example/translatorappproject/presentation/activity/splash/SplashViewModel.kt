package com.example.translatorappproject.presentation.activity.splash

import android.app.Activity
import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.ads.AdSlots
import com.example.translatorappproject.data.ads.InterstitialAdsManager
import com.example.translatorappproject.data.ads.NativeAdsManager
import com.example.translatorappproject.data.local.datastore.AdsPreferenceDataSource
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.example.translatorappproject.presentation.base.MviViewModel
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashViewModel(
    private val remoteConfigRepository: RemoteConfigRepository,
    private val adsPreferenceDataSource: AdsPreferenceDataSource,
) : MviViewModel<SplashContract.State, SplashContract.Event, SplashContract.Effect>(
    initialState = SplashContract.State()
) {

    override fun handleEvent(event: SplashContract.Event) = Unit

    fun start(activity: Activity) {
        remoteConfigRepository.syncRemoteConfigs(FirebaseRemoteConfig.getInstance())

        viewModelScope.launch {
            val isSub = adsPreferenceDataSource.isAdsBlocked()
            updateState { copy(isSubUser = isSub, subResolved = true) }
            if (isSub) {
                delay(MIN_SPLASH_MS)
                navigateNext()
                return@launch
            }

            val nativeJob = async {
                NativeAdsManager.load(activity, AdSlots.SPL_NATIVE, remoteConfigRepository)
            }
            delay(MIN_SPLASH_MS)

            val nativeAd = withTimeoutOrNull(NATIVE_LOAD_TIMEOUT_MS - MIN_SPLASH_MS) { nativeJob.await() }
            if (nativeAd != null) {
                updateState { copy(phase = SplashContract.Phase.ShowingNative, nativeAd = nativeAd) }
                delay(NATIVE_SHOW_DURATION_MS)
            }

            updateState { copy(phase = SplashContract.Phase.LoadingInter) }
            val interAd = withTimeoutOrNull(INTER_LOAD_TIMEOUT_MS) {
                InterstitialAdsManager.load(activity, AdSlots.SPL_INTER, remoteConfigRepository)
            }

            if (interAd != null) {
                updateState { copy(phase = SplashContract.Phase.ShowingInter) }
                InterstitialAdsManager.show(activity, interAd) {
                    currentState.nativeAd?.destroy()
                    navigateNext()
                }
            } else {
                currentState.nativeAd?.destroy()
                navigateNext()
            }
        }
    }

    private fun navigateNext() {
        viewModelScope.launch {
            if (adsPreferenceDataSource.isFirstOpen()) {
                sendEffect(SplashContract.Effect.NavigateToOnboarding)
            } else {
                sendEffect(SplashContract.Effect.NavigateToMain)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        currentState.nativeAd?.destroy()
    }

    companion object {
        private const val MIN_SPLASH_MS = 1500L
        private const val NATIVE_LOAD_TIMEOUT_MS = 6000L
        private const val NATIVE_SHOW_DURATION_MS = 2000L
        private const val INTER_LOAD_TIMEOUT_MS = 8000L
    }
}
