package com.example.translatorappproject.presentation.feature.home

import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.data.ads.AdSlots
import com.example.translatorappproject.data.ads.resolveAdIdFlow
import com.example.translatorappproject.data.local.datastore.AdsPreferenceDataSource
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.example.translatorappproject.presentation.base.MviViewModel
import com.example.translatorappproject.utils.config.RemoteConfigKeys
import com.example.translatorappproject.utils.config.Url
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeViewModel(
    private val adsPreferenceDataSource: AdsPreferenceDataSource,
    private val remoteConfigRepository: RemoteConfigRepository,
) : MviViewModel<HomeContract.State, HomeContract.Event, HomeContract.Effect>(
    initialState = HomeContract.State()
) {
    // true nếu user đã earned trong session, quyết định đóng dialog hay k
    private var rewardEarnedThisSession = false

    init {
        observeAdsBlockState()
        observeRemoteConfig()
    }

    private fun observeAdsBlockState() {
        viewModelScope.launch {
            adsPreferenceDataSource.adsBlockedUntil.collect { blockedUntil ->
                val now = System.currentTimeMillis()
                val isBlocked = now < blockedUntil
                val remaining = if (isBlocked) blockedUntil - now else 0L
                updateState {
                    copy(
                        isAdsBlocked = isBlocked,
                        adsRemainingMs = remaining,
                        adsBlockLoaded = true,
                    )
                }
                if (isBlocked) tickRemainingTime(blockedUntil)
            }
        }
    }

    // tick mỗi phút update countdown
    private fun tickRemainingTime(blockedUntil: Long) {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val remaining = maxOf(0L, blockedUntil - System.currentTimeMillis())
                updateState { copy(adsRemainingMs = remaining, isAdsBlocked = remaining > 0) }
                if (remaining <= 0) break
            }
        }
    }

    private fun observeRemoteConfig() {
        viewModelScope.launch {
            remoteConfigRepository.resolveAdIdFlow(AdSlots.HOME_BANNER)
                .collect { adId -> updateState { copy(bannerAdId = adId) } }
        }
        viewModelScope.launch {
            remoteConfigRepository.resolveAdIdFlow(AdSlots.HOME_REWARD)
                .collect { adId -> updateState { copy(rewardAdId = adId) } }
        }
        viewModelScope.launch {
            remoteConfigRepository.getRemoteConfigValueFlow(RemoteConfigKeys.REWARD_ADS_WATCH_COUNT)
                .collect { count ->
                    updateState { copy(rewardAdsRequiredCount = count.coerceAtLeast(1)) }
                }
        }
        viewModelScope.launch {
            remoteConfigRepository.getRemoteConfigValueFlow(RemoteConfigKeys.REWARD_BLOCK_DAYS)
                .collect { days ->
                    updateState { copy(rewardBlockDays = days.coerceAtLeast(1)) }
                }
        }
    }

    override fun handleEvent(event: HomeContract.Event) {
        when (event) {
            is HomeContract.Event.OnTabSelected ->
                updateState { copy(selectedTab = event.tab) }

            is HomeContract.Event.OnDrawerItemClick ->
                handleDrawerItem(event.item)

            HomeContract.Event.OnCrownClick -> {
                rewardEarnedThisSession = false
                updateState { copy(showRewardDialog = true, rewardWatchedCount = 0) }
            }

            HomeContract.Event.OnDismissRewardDialog ->
                updateState { copy(showRewardDialog = false, rewardWatchedCount = 0) }

            HomeContract.Event.OnWatchAdsClick -> {
                rewardEarnedThisSession = false
                updateState { copy(isRewardAdLoading = true) }
                sendEffect(HomeContract.Effect.ShowRewardAd)
            }

            is HomeContract.Event.OnRewardAdLoading ->
                updateState { copy(isRewardAdLoading = event.isLoading) }

            HomeContract.Event.OnRewardEarned -> {
                rewardEarnedThisSession = true
                handleRewardEarned()
            }

            HomeContract.Event.OnRewardAdClosed -> {
                updateState { copy(isRewardAdLoading = false) }
                if (!rewardEarnedThisSession) {
                    // user skip ad → đóng dialog
                    updateState { copy(showRewardDialog = false) }
                }
                sendEffect(HomeContract.Effect.PreloadRewardAd)
            }

            HomeContract.Event.OnRewardAdFailed -> {
                updateState { copy(isRewardAdLoading = false) }
                sendEffect(HomeContract.Effect.ShowToast("Ad not available, please try again"))
            }
        }
    }

    private fun handleRewardEarned() {
        val newWatchedCount = state.value.rewardWatchedCount + 1
        val required = state.value.rewardAdsRequiredCount
        val blockDays = state.value.rewardBlockDays

        if (newWatchedCount >= required) {
            viewModelScope.launch {
                adsPreferenceDataSource.blockAdsFor(blockDays)
            }
            updateState {
                copy(
                    isRewardAdLoading = false,
                    rewardWatchedCount = 0,
                    showRewardDialog = false,
                )
            }
            val msg = "Ads removed for $blockDays day${if (blockDays > 1) "s" else ""}! 🎉"
            sendEffect(HomeContract.Effect.ShowToast(msg))
        } else {
            // chưa đủ lượt, giữ dialog
            updateState {
                copy(
                    isRewardAdLoading = false,
                    rewardWatchedCount = newWatchedCount,
                    showRewardDialog = true,
                )
            }
        }
    }

    private fun handleDrawerItem(item: DrawerItem) {
        when (item) {
            DrawerItem.Privacy -> sendEffect(HomeContract.Effect.OpenUrl(Url.PRIVACY_POLICY))
            DrawerItem.Terms   -> sendEffect(HomeContract.Effect.OpenUrl(Url.TERM_OF_SERVICE))
            DrawerItem.Rate    -> sendEffect(HomeContract.Effect.RateOnPlayStore)
            DrawerItem.Share   -> sendEffect(HomeContract.Effect.ShareApp)
        }
    }
}
