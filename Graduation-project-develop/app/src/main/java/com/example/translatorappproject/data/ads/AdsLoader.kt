package com.example.translatorappproject.data.ads

import android.content.Context
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object AdsLoader {

    suspend fun loadInterstitialAd(
        context: Context,
        adUnitId: String
    ): InterstitialAd? = suspendCancellableCoroutine { cont ->
        InterstitialAd.load(
            context,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    if (cont.isActive) cont.resume(ad)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        )
    }

    suspend fun loadNativeAd(
        context: Context,
        adUnitId: String
    ): NativeAd? = suspendCancellableCoroutine { cont ->
        val adLoader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { nativeAd ->
                if (cont.isActive) cont.resume(nativeAd)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (cont.isActive) cont.resume(null)
                }
            })
            .build()
        adLoader.loadAd(AdRequest.Builder().build())
    }
}
