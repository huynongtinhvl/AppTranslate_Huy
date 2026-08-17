package com.example.translatorappproject.data.ads

import android.app.Activity
import android.content.Context
import com.example.translatorappproject.domain.repository.RemoteConfigRepository
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd

object InterstitialAdsManager {

    suspend fun load(
        context: Context,
        slot: InterstitialAdSlot,
        remoteConfigRepository: RemoteConfigRepository,
    ): InterstitialAd? {
        val adId = remoteConfigRepository.resolveAdId(slot) ?: return null
        return AdsLoader.loadInterstitialAd(context, adId)
    }

    fun show(activity: Activity, ad: InterstitialAd, onDone: () -> Unit) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = onDone()
            override fun onAdFailedToShowFullScreenContent(adError: AdError) = onDone()
        }
        ad.show(activity)
    }
}
