package com.example.translatorappproject.presentation.activity.onboarding

import android.view.LayoutInflater
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.ads.bindNativeAd
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardingScreen(
    onNavigateToMain: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { OnboardingViewModel.TOTAL_PAGES })
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadAds(context)
    }

    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.onPageChanged(pagerState.currentPage)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                OnboardingContract.Effect.NavigateToMain -> onNavigateToMain()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = state.currentPage != OnboardingViewModel.PAGE_FULL_AD,
        ) { page ->
            if (page == OnboardingViewModel.PAGE_FULL_AD) {
                FullAdPage(
                    nativeAd = state.fullNativeAd,
                    isLoading = state.isFullAdLoading,
                    showSkip = state.showSkip,
                    onSkip = { viewModel.handleEvent(OnboardingContract.Event.Skip) },
                )
            } else {
                val config = state.pages.getOrNull(page) ?: OnboardingPageConfig()
                ContentPage(
                    config = config,
                    nativeAd = state.smallNativeAd,
                    isAdLoading = state.isSmallAdLoading,
                    isLastPage = page == OnboardingViewModel.TOTAL_PAGES - 1,
                    currentPage = state.currentPage,
                    totalPages = OnboardingViewModel.TOTAL_PAGES,
                    onNext = { viewModel.handleEvent(OnboardingContract.Event.NextPage) },
                    onGetStarted = { viewModel.handleEvent(OnboardingContract.Event.GetStarted) },
                )
            }
        }
    }
}

@Composable
private fun ContentPage(
    config: OnboardingPageConfig,
    nativeAd: NativeAd?,
    isAdLoading: Boolean,
    isLastPage: Boolean,
    currentPage: Int,
    totalPages: Int,
    onNext: () -> Unit,
    onGetStarted: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Top 60% — image + text overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f)
                .statusBarsPadding()
        ) {
            if (config.imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = config.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFFD0D0D0)))
            }

            // Text + action overlay at bottom of image
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 11.dp, end = 11.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = config.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = config.description,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = if (isLastPage) onGetStarted else onNext,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = if (isLastPage) "Get Started →" else "Next →",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Dots indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalPages) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == currentPage) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == currentPage) MaterialTheme.colorScheme.primary
                            else Color(0xFFCCCCCC)
                        )
                )
                if (index < totalPages - 1) Spacer(Modifier.width(6.dp))
            }
        }

        // Bottom 40% — native ad
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isAdLoading -> NativeAdShimmer(Modifier.fillMaxSize())
                nativeAd != null -> SmallNativeAdView(nativeAd, Modifier.fillMaxSize())
                else -> Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)))
            }
        }
    }
}

@Composable
private fun FullAdPage(
    nativeAd: NativeAd?,
    isLoading: Boolean,
    showSkip: Boolean,
    onSkip: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0D0904))) {
        when {
            isLoading -> CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
            nativeAd != null -> FullNativeAdView(
                nativeAd = nativeAd,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 16.dp, top = 8.dp)
        ) {
            AnimatedVisibility(visible = showSkip, enter = fadeIn(), exit = fadeOut()) {
                TextButton(onClick = onSkip) {
                    Text(
                        text = "Skip",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeAdShimmer(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val shimmer = LayoutInflater.from(ctx)
                .inflate(R.layout.layout_loading_native_onb, null) as ShimmerFrameLayout
            shimmer.startShimmer()
            shimmer
        }
    )
}

@Composable
private fun SmallNativeAdView(nativeAd: NativeAd, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val view = LayoutInflater.from(ctx)
                .inflate(R.layout.layout_ad_native_ob_1, null) as NativeAdView
            bindNativeAd(view, nativeAd)
            view
        },
        update = { view -> bindNativeAd(view, nativeAd) }
    )
}

@Composable
private fun FullNativeAdView(nativeAd: NativeAd, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val view = LayoutInflater.from(ctx)
                .inflate(R.layout.layout_ad_native_ob_large, null) as NativeAdView
            bindNativeAd(view, nativeAd)
            view
        },
        update = { view -> bindNativeAd(view, nativeAd) }
    )
}

