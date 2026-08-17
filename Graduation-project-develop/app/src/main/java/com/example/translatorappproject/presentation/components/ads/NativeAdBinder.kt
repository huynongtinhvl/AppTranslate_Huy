package com.example.translatorappproject.presentation.components.ads

import android.widget.Button
import android.widget.TextView
import com.example.translatorappproject.R
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

fun bindNativeAd(adView: NativeAdView, nativeAd: NativeAd) {
    val headline = adView.findViewById<TextView>(R.id.ad_headline)
    val media = adView.findViewById<MediaView>(R.id.ad_media)
    val cta = adView.findViewById<Button>(R.id.ad_call_to_action)

    adView.headlineView = headline
    adView.mediaView = media
    adView.callToActionView = cta

    headline.text = nativeAd.headline
    nativeAd.callToAction?.let { cta.text = it } ?: run { cta.visibility = android.view.View.GONE }
    nativeAd.mediaContent?.let { media.mediaContent = it }

    adView.setNativeAd(nativeAd)
}
