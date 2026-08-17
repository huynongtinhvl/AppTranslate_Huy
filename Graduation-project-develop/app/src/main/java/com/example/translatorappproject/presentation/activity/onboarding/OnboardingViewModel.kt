package com.example.translatorappproject.presentation.activity.onboarding

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.ads.AdSlots
import com.example.translatorappproject.data.ads.NativeAdsManager
import com.example.translatorappproject.data.local.datastore.AdsPreferenceDataSource
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.example.translatorappproject.presentation.base.MviViewModel
import com.example.translatorappproject.utils.config.RemoteConfigKeys
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

class OnboardingViewModel(
    private val adsPreferenceDataSource: AdsPreferenceDataSource,
    private val remoteConfigRepository: RemoteConfigRepository,
) : MviViewModel<OnboardingContract.State, OnboardingContract.Event, OnboardingContract.Effect>(
    OnboardingContract.State()
) {

    private var adsLoaded = false

    init {
        viewModelScope.launch {
            remoteConfigRepository
                .getRemoteConfigValueFlow(RemoteConfigKeys.ONBOARDING_CONFIG)
                .collect { rawJson -> updateState { copy(pages = parsePages(rawJson)) } }
        }
    }

    fun loadAds(context: Context) {
        if (adsLoaded) return
        adsLoaded = true
        viewModelScope.launch {
            launch {
                val ad = withTimeoutOrNull(AD_LOAD_TIMEOUT_MS) {
                    NativeAdsManager.load(context, AdSlots.OB_NATIVE_SMALL, remoteConfigRepository)
                }
                updateState { copy(smallNativeAd = ad, isSmallAdLoading = false) }
            }
            launch {
                val ad = withTimeoutOrNull(AD_LOAD_TIMEOUT_MS) {
                    NativeAdsManager.load(context, AdSlots.OB_NATIVE_FULL, remoteConfigRepository)
                }
                updateState { copy(fullNativeAd = ad, isFullAdLoading = false) }
            }
        }
    }

    override fun handleEvent(event: OnboardingContract.Event) {
        when (event) {
            OnboardingContract.Event.NextPage -> {
                val next = currentState.currentPage + 1
                if (next >= TOTAL_PAGES) {
                    finish()
                } else {
                    updateState { copy(currentPage = next, showSkip = false) }
                    if (next == PAGE_FULL_AD) startSkipTimer()
                }
            }
            OnboardingContract.Event.Skip -> {
                val next = currentState.currentPage + 1
                if (next >= TOTAL_PAGES) finish()
                else updateState { copy(currentPage = next, showSkip = false) }
            }
            OnboardingContract.Event.GetStarted -> finish()
        }
    }

    fun onPageChanged(page: Int) {
        if (page == currentState.currentPage) return
        updateState { copy(currentPage = page, showSkip = false) }
        if (page == PAGE_FULL_AD) startSkipTimer()
    }

    private fun startSkipTimer() {
        viewModelScope.launch {
            delay(SKIP_DELAY_MS)
            if (currentState.currentPage == PAGE_FULL_AD) {
                updateState { copy(showSkip = true) }
            }
        }
    }

    private fun finish() {
        viewModelScope.launch {
            adsPreferenceDataSource.setFirstOpenDone()
            sendEffect(OnboardingContract.Effect.NavigateToMain)
        }
    }

    override fun onCleared() {
        super.onCleared()
        currentState.smallNativeAd?.destroy()
        currentState.fullNativeAd?.destroy()
    }

    private fun parsePages(rawJson: String): List<OnboardingPageConfig> = try {
        json.decodeFromString<List<OnboardingPageConfig>>(rawJson)
            .take(TOTAL_PAGES)
            .let { parsed ->
                parsed + List(maxOf(0, TOTAL_PAGES - parsed.size)) { OnboardingPageConfig() }
            }
    } catch (_: Exception) {
        List(TOTAL_PAGES) { OnboardingPageConfig() }
    }

    companion object {
        const val TOTAL_PAGES = 4
        const val PAGE_FULL_AD = 2
        private const val SKIP_DELAY_MS = 3000L
        private const val AD_LOAD_TIMEOUT_MS = 10_000L
    }
}
