package com.example.translatorappproject.data.ads

import android.content.Context
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.google.android.gms.ads.nativead.NativeAd

object NativeAdsManager {

    suspend fun load(
        context: Context,
        slot: NativeAdSlot,
        remoteConfigRepository: RemoteConfigRepository,
    ): NativeAd? {
        val adId = remoteConfigRepository.resolveAdId(slot) ?: return null
        return AdsLoader.loadNativeAd(context, adId)
    }
}
