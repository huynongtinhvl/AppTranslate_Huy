package com.example.translatorappproject.data.ads

import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

suspend fun RemoteConfigRepository.resolveAdId(slot: NativeAdSlot): String? {
    val showHigh = getRemoteConfigValueFlow(slot.highKey).first()
    val showNormal = getRemoteConfigValueFlow(slot.normalKey).first()
    return when {
        showHigh -> slot.highId
        showNormal -> slot.normalId
        else -> null
    }
}

suspend fun RemoteConfigRepository.resolveAdId(slot: InterstitialAdSlot): String? {
    val showHigh = getRemoteConfigValueFlow(slot.highKey).first()
    val showNormal = getRemoteConfigValueFlow(slot.normalKey).first()
    return when {
        showHigh -> slot.highId
        showNormal -> slot.normalId
        else -> null
    }
}

fun RemoteConfigRepository.resolveAdIdFlow(slot: BannerAdSlot): Flow<String?> =
    combine(
        getRemoteConfigValueFlow(slot.highKey),
        getRemoteConfigValueFlow(slot.normalKey),
    ) { showHigh, showNormal ->
        when {
            showHigh -> slot.highId
            showNormal -> slot.normalId
            else -> null
        }
    }

fun RemoteConfigRepository.resolveAdIdFlow(slot: RewardAdSlot): Flow<String?> =
    combine(
        getRemoteConfigValueFlow(slot.highKey),
        getRemoteConfigValueFlow(slot.normalKey),
    ) { showHigh, showNormal ->
        when {
            showHigh -> slot.highId
            showNormal -> slot.normalId
            else -> null
        }
    }
