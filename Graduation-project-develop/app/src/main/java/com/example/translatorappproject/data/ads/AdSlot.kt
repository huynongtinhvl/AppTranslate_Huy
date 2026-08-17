package com.example.translatorappproject.data.ads

import com.example.translatorappproject.utils.config.DataKey

data class NativeAdSlot(
    val highId: String,
    val normalId: String,
    val highKey: DataKey<Boolean>,
    val normalKey: DataKey<Boolean>,
)

data class InterstitialAdSlot(
    val highId: String,
    val normalId: String,
    val highKey: DataKey<Boolean>,
    val normalKey: DataKey<Boolean>,
)

data class BannerAdSlot(
    val highId: String,
    val normalId: String,
    val highKey: DataKey<Boolean>,
    val normalKey: DataKey<Boolean>,
)

data class RewardAdSlot(
    val highId: String,
    val normalId: String,
    val highKey: DataKey<Boolean>,
    val normalKey: DataKey<Boolean>,
    val preloadKey: String,
)
