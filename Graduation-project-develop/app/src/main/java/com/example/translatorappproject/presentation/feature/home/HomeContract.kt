package com.example.translatorappproject.presentation.feature.home

import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object HomeContract {

    data class State(
        val selectedTab: HomeTab = HomeTab.TextTranslator,

        val bannerAdId: String? = null,
        val rewardAdId: String? = null,
        val rewardAdsRequiredCount: Int = 1,
        val rewardBlockDays: Int = 1,
        val isAdsBlocked: Boolean = false,
        val adsRemainingMs: Long = 0L,
        // false cho đến khi đọc dc DataStore, tránh shimmer flash
        val adsBlockLoaded: Boolean = false,
        val showRewardDialog: Boolean = false,
        val isRewardAdLoading: Boolean = false,
        val rewardWatchedCount: Int = 0,
    ) : UiState

    sealed interface Event : UiEvent {
        data class OnTabSelected(val tab: HomeTab) : Event
        data class OnDrawerItemClick(val item: DrawerItem) : Event
        data object OnCrownClick : Event
        data object OnWatchAdsClick : Event
        data object OnDismissRewardDialog : Event
        data class OnRewardAdLoading(val isLoading: Boolean) : Event
        data object OnRewardEarned : Event
        data object OnRewardAdClosed : Event
        data object OnRewardAdFailed : Event
    }

    sealed interface Effect : UiEffect {
        data class OpenUrl(val url: String) : Effect
        data object RateOnPlayStore : Effect
        data object ShareApp : Effect
        data object ShowRewardAd : Effect
        data object PreloadRewardAd : Effect
        data class ShowToast(val message: String) : Effect
    }
}
