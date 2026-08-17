package com.example.translatorappproject.data.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.translatorappproject.data.ads.AdState
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object RewardAdsManager {

    private const val TAG = "RewardAdsManager"

    private val preloadAds = mutableMapOf<String, RewardedAd?>()
    private val loadingKeys = mutableSetOf<String>()

    fun preload(context: Context, adUnitId: String, key: String) {
        if (loadingKeys.contains(key) || preloadAds[key] != null) {
            Log.d(TAG, "preload skipped – already loading or ready: key=$key")
            return
        }
        Log.d(TAG, "preloading reward ad: key=$key, adUnitId=$adUnitId")
        loadingKeys.add(key)
        RewardedAd.load(
            context.applicationContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "preload success: key=$key")
                    preloadAds[key] = ad
                    loadingKeys.remove(key)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "preload failed: key=$key, error=${error.message}")
                    preloadAds.remove(key)
                    loadingKeys.remove(key)
                }
            }
        )
    }

    fun isReady(key: String): Boolean = preloadAds[key] != null
    fun isLoading(key: String): Boolean = loadingKeys.contains(key)

    fun show(
        activity: Activity,
        key: String,
        adUnitId: String,
        onState: (AdState) -> Unit,
    ) {
        val preloaded = preloadAds.remove(key)
        if (preloaded != null) {
            showInternal(activity, preloaded, onState)
        } else {
            Log.d(TAG, "show – no preloaded ad, loading on demand: key=$key")
            onState(AdState.Loading)
            RewardedAd.load(
                activity.applicationContext,
                adUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        onState(AdState.Idle)
                        showInternal(activity, ad, onState)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "on-demand load failed: ${error.message}")
                        onState(AdState.Failed(error.message))
                    }
                }
            )
        }
    }

    private fun showInternal(
        activity: Activity,
        ad: RewardedAd,
        onState: (AdState) -> Unit,
    ) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "reward ad dismissed")
                onState(AdState.Dismissed)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "reward ad failed to show: ${adError.message}")
                onState(AdState.Failed(adError.message))
            }
        }
        ad.show(activity) {
            Log.d(TAG, "user earned reward")
            onState(AdState.Earned)
        }
    }
}
