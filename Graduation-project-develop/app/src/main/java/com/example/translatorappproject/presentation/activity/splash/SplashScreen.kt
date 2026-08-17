package com.example.translatorappproject.presentation.activity.splash

import android.annotation.SuppressLint
import android.app.Activity
import android.view.LayoutInflater
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.ads.bindNativeAd
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@SuppressLint("ContextCastToActivity")
@Composable
fun SplashScreen(
    onNavigateToMain: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: SplashViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current as Activity

    LaunchedEffect(Unit) {
        viewModel.start(activity)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                SplashContract.Effect.NavigateToMain -> onNavigateToMain()
                SplashContract.Effect.NavigateToOnboarding -> onNavigateToOnboarding()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TranslatorPrimary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f)
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_app),
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(32.dp))
                CircularProgressIndicator(color = Color.White)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
                .background(Color.White)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            val nativeAd = state.nativeAd
            when {
                // chờ biết sub status rồi mới render, tránh shimmer flash
                !state.subResolved -> Unit
                state.isSubUser -> Unit
                nativeAd != null -> NativeAdViewCompose(
                    nativeAd = nativeAd,
                    modifier = Modifier.fillMaxSize()
                )
                else -> NativeAdShimmer(modifier = Modifier.fillMaxSize())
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
private fun NativeAdViewCompose(
    nativeAd: NativeAd,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val view = LayoutInflater.from(ctx)
                .inflate(R.layout.layout_ad_native_lfo_1, null) as NativeAdView
            bindNativeAd(view, nativeAd)
            view
        },
        update = { view -> bindNativeAd(view, nativeAd) }
    )
}

// ---------------------------------------------------------------------------
// Preview-only stateless composable (replaces AndroidView with placeholder)
// ---------------------------------------------------------------------------

@Composable
private fun SplashPreviewContent(state: SplashContract.State) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TranslatorPrimary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f)
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_app),
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(32.dp))
                CircularProgressIndicator(color = Color.White)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
                .background(Color.White)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            when {
                !state.subResolved -> Unit
                state.isSubUser -> Unit
                else -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Native Ad",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews — cover "loading ad" (shimmer area visible) and "subscriber" (no ad)
// ---------------------------------------------------------------------------

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Splash - Loading Native Ad")
@Composable
private fun SplashLoadingAdPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        SplashPreviewContent(
            state = SplashContract.State(
                subResolved = true,
                isSubUser = false,
                nativeAd = null
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Splash - Subscriber (No Ad)")
@Composable
private fun SplashSubscriberPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        SplashPreviewContent(
            state = SplashContract.State(
                subResolved = true,
                isSubUser = true
            )
        )
    }
}
