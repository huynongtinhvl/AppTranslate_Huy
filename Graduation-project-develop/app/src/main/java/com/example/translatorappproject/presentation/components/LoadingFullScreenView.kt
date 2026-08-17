package com.example.translatorappproject.presentation.components

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.scrimLight
import com.aisong.design_system.component.anim.LoadingComponent
import com.skydoves.cloudy.cloudy

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun LoadingFullScreenView(
    modifier: Modifier = Modifier,
    title: Int = R.string.loading_prompt_title,
    description: Int = R.string.loading_prompt_description,
    textHorizontalPadding: Dp = 24.dp,
    onSpeedupClick: () -> Unit = {},
    isShowSpeedUp: Boolean = true
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = R.drawable.img_loading_back_ground,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .cloudy(28),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier.fillMaxSize()
                .background(color = scrimLight.copy(alpha = 0.6f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LoadingComponent(
                title = stringResource(title),
                description = stringResource(description),
                showSpeedUp = isShowSpeedUp,
                onSpeedUpClick = onSpeedupClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = textHorizontalPadding)
                    .weight(1f)
            )

            /*
            NativeAdContainer(
                modifier = Modifier
                    .allowSystemNavigationGestures()
                    .heightIn(max = screenHeight * 0.45f)
                    .fillMaxWidth(),
                highAdId = BuildConfig.native_loading_high,
                normalAdId = BuildConfig.native_loading,
                highRemoteKey = RemoteConfigKeys.NATIVE_LOADING_HIGH,
                normalRemoteKey = RemoteConfigKeys.NATIVE_LOADING,
                preloadKey = NativePreloadKey.NATIVE_AD_LOADING_PRELOAD_KEY,
                shouldReloadAds = true
            )

             */
        }
    }
}

@Preview
@Composable
private fun LoadingFullScreenViewPreview() {
    LoadingFullScreenView(
        modifier = Modifier.fillMaxSize()
    )
}