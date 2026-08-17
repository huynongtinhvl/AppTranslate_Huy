package com.example.translatorappproject.presentation.components.ads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import kotlinx.coroutines.delay

@Composable
fun BannerAdContainer(
    adUnitId: String?,
    modifier: Modifier = Modifier,
    reloadIntervalMs: Long = 5_000L,
) {
    val unitId = adUnitId ?: return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()

    // adaptive banner: fill width, lấy height theo device
    val adSize = remember {
        val dm = context.resources.displayMetrics
        val adWidth = (dm.widthPixels / dm.density).toInt()
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
    }
    val bannerHeightDp = adSize.height.dp

    // lần đầu load xong thì AdView giữ nguyên, reload sau k flash shimmer lại
    var hasEverLoaded by remember { mutableStateOf(false) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    val adView = remember {
        AdView(context).apply {
            setAdSize(adSize)
            this.adUnitId = unitId
        }
    }

    DisposableEffect(adView) {
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                hasEverLoaded = true
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                reloadTrigger++ // retry sau delay
            }

            override fun onAdImpression() {
                reloadTrigger++ // reload sau impression
            }
        }
        onDispose { adView.destroy() }
    }

    LaunchedEffect(reloadTrigger) {
        if (reloadTrigger > 0) {
            delay(reloadIntervalMs)
            while (!lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                delay(500L)
            }
        }
        // k reset hasEverLoaded — ad cũ vẫn show đến khi ad mới đến, k fallback shimmer
        adView.loadAd(AdRequest.Builder().build())
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeightDp)
            .background(Color.White)
    ) {
        if (hasEverLoaded) {
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // shimmer placeholder khi chưa load xong
            AndroidView(
                factory = { ctx ->
                    ShimmerFrameLayout(ctx).apply {
                        addView(
                            android.view.View(ctx).apply {
                                setBackgroundColor(android.graphics.Color.parseColor("#E0E0E0"))
                                layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        )
                        startShimmer()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
