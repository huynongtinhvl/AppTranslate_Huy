package com.example.translatorappproject.data.ads

import com.example.translatorappproject.BuildConfig
import com.example.translatorappproject.utils.config.RemoteConfigKeys
import com.example.translatorappproject.utils.config.RewardPreloadKey

object AdSlots {

    val SPL_NATIVE = NativeAdSlot(
        highId = BuildConfig.show_spl_native_high,
        normalId = BuildConfig.show_spl_native,
        highKey = RemoteConfigKeys.SHOW_SPL_NATIVE_HIGH,
        normalKey = RemoteConfigKeys.SHOW_SPL_NATIVE,
    )

    val SPL_INTER = InterstitialAdSlot(
        highId = BuildConfig.show_spl_inter_high,
        normalId = BuildConfig.show_spl_inter,
        highKey = RemoteConfigKeys.SHOW_SPL_INTER_HIGH,
        normalKey = RemoteConfigKeys.SHOW_SPL_INTER,
    )

    val OB_NATIVE_SMALL = NativeAdSlot(
        highId = BuildConfig.show_ob_native_small_high,
        normalId = BuildConfig.show_ob_native_small,
        highKey = RemoteConfigKeys.SHOW_OB_NATIVE_SMALL_HIGH,
        normalKey = RemoteConfigKeys.SHOW_OB_NATIVE_SMALL,
    )

    val OB_NATIVE_FULL = NativeAdSlot(
        highId = BuildConfig.show_ob_native_full_high,
        normalId = BuildConfig.show_ob_native_full,
        highKey = RemoteConfigKeys.SHOW_OB_NATIVE_FULL_HIGH,
        normalKey = RemoteConfigKeys.SHOW_OB_NATIVE_FULL,
    )

    val HOME_BANNER = BannerAdSlot(
        highId = BuildConfig.show_home_banner_high,
        normalId = BuildConfig.show_home_banner,
        highKey = RemoteConfigKeys.SHOW_HOME_BANNER_HIGH,
        normalKey = RemoteConfigKeys.SHOW_HOME_BANNER,
    )

    val HOME_REWARD = RewardAdSlot(
        highId = BuildConfig.show_home_reward_high,
        normalId = BuildConfig.show_home_reward,
        highKey = RemoteConfigKeys.SHOW_HOME_REWARD_HIGH,
        normalKey = RemoteConfigKeys.SHOW_HOME_REWARD,
        preloadKey = RewardPreloadKey.REWARD_AD_HOME_PRELOAD_KEY,
    )
}
