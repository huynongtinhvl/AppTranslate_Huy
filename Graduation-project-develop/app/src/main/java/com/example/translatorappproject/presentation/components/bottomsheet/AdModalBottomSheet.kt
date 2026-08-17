package com.example.translatorappproject.presentation.components.bottomsheet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.ButtonNormal
import com.example.translatorappproject.presentation.components.ButtonStrokeLinear
import com.example.translatorappproject.presentation.components.HideSystemBarsInDialog
import com.example.translatorappproject.presentation.theme.ComponentSize
import com.example.translatorappproject.presentation.theme.CustomTypography
import com.example.translatorappproject.presentation.theme.Radius
import com.example.translatorappproject.presentation.theme.bgBottomSheet
import com.example.translatorappproject.presentation.theme.onPrimaryLight
import com.example.translatorappproject.presentation.theme.onTertiaryLight
import com.example.translatorappproject.presentation.theme.primaryContainerLight
import com.example.translatorappproject.presentation.theme.progressBackground
import com.example.translatorappproject.presentation.theme.surfaceLight
import com.skydoves.cloudy.cloudy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdModalBottomSheet(
    title: String = stringResource(R.string.ad_modal_title_image),
    isShowPremiumButton: Boolean = false,
    previewImageUrl: String?,
    adsWatched: Int,
    adsRequired: Int,
    isLoadingRewardAds: Boolean = false,
    isLockWatchAds: Boolean = false,
    onWatchAdClick: () -> Unit,
    onGoPremiumClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val progress = remember { Animatable(0f) }
    val alphaProgress = remember { Animatable(0f) }
    val targetProgress = .7f
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = targetProgress,
            animationSpec = tween(
                durationMillis = 3000,
                easing = LinearEasing
            ),
        )
        alphaProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 200,
                easing = LinearEasing
            ),
        )
    }
    val isShowButtonCTA = progress.value == targetProgress
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = Radius.xxl, topEnd = Radius.xxl),
        containerColor = bgBottomSheet,
        dragHandle = { DragHandle() },
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        modifier = modifier
    ) {
        HideSystemBarsInDialog()
        AdModalContent(
            title = title,
            isShowPremiumButton = isShowPremiumButton,
            previewImageUrl = previewImageUrl,
            adsWatched = adsWatched,
            adsRequired = adsRequired,
            isLoadingRewardAds = isLoadingRewardAds,
            isLockWatchAds = isLockWatchAds,
            progress = progress.value,
            alphaProgress = alphaProgress.value,
            isShowButtonCTA = isShowButtonCTA,
            onWatchAdClick = onWatchAdClick,
            onGoPremiumClick = onGoPremiumClick
        )
    }
}

@Composable
fun AdModalContent(
    title: String = stringResource(R.string.ad_modal_title_image),
    isShowPremiumButton: Boolean = false,
    previewImageUrl: String?,
    adsWatched: Int,
    adsRequired: Int,
    isLoadingRewardAds: Boolean = false,
    isLockWatchAds: Boolean = false,
    progress: Float,
    alphaProgress: Float,
    isShowButtonCTA: Boolean,
    onWatchAdClick: () -> Unit,
    onGoPremiumClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgBottomSheet)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = CustomTypography.titleMedium,
            color = onPrimaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (previewImageUrl != null) {
            BlurredPreviewImage(imageUrl = previewImageUrl)
        } else {
            Box(
                modifier = Modifier
                    .size(208.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Color.Gray)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ProgressSection(
            progress = progress,
            alphaProgress = alphaProgress,
            adsWatched = adsWatched,
            adsRequired = adsRequired,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.ad_modal_description),
            style = CustomTypography.bodyMediumMedium,
            color = onTertiaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        ActionButtons(
            isShowPremiumButton = isShowPremiumButton,
            adsWatched = adsWatched,
            isLoadingRewardAds = isLoadingRewardAds,
            adsRequired = adsRequired,
            isShowButtonAds = !isLockWatchAds,
            isShowButtons = isShowButtonCTA,
            onWatchAdClick = onWatchAdClick,
            onGoPremiumClick = onGoPremiumClick,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun DragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(vertical = 12.dp)
            .width(84.dp)
            .height(4.dp)
            .background(
                color = onTertiaryLight,
                shape = RoundedCornerShape(Radius.xs)
            )
    )
}

@Composable
fun BlurredPreviewImage(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(208.dp)
            .clip(RoundedCornerShape(Radius.md))
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(300)
                .size(300, 300)
                .error(R.drawable.img_generate_error)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build(),
            error = painterResource(R.drawable.img_generate_error),
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .cloudy(50),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun ProgressSection(
    progress: Float,
    alphaProgress: Float,
    adsWatched: Int,
    adsRequired: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(Radius.xs))
                .background(progressBackground)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_progress),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = alphaProgress
                    }
                    .fillMaxHeight()
                    .align(Alignment.BottomEnd)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(
                        shape = RoundedCornerShape(Radius.xs),
                        color = primaryContainerLight,
                    )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (adsWatched < adsRequired) {
            Text(
                modifier = Modifier.padding(end = 12.dp),
                text = stringResource(R.string.ad_modal_unlock_now),
                style = CustomTypography.bodySmallSemiBold.copy(
                    color = primaryContainerLight,
                )
            )
        }
    }
}

@Composable
private fun ActionButtons(
    modifier: Modifier = Modifier,
    isShowPremiumButton: Boolean,
    isShowButtonAds: Boolean,
    isLoadingRewardAds: Boolean = false,
    adsWatched: Int,
    adsRequired: Int,
    onWatchAdClick: () -> Unit,
    onGoPremiumClick: () -> Unit,
    isShowButtons: Boolean
) {

    AnimatedVisibility(
        visible = isShowButtons,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isShowButtonAds) {
                ButtonNormal(
                    onClick = { if (!isLoadingRewardAds) onWatchAdClick() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ComponentSize.buttonHeight),
                    shape = RoundedCornerShape(Radius.lg)
                ) {
                    Text(
                        text = stringResource(R.string.ad_modal_watch_ads, adsWatched, adsRequired),
                        style = CustomTypography.bodyMediumSemiBold,
                        color = surfaceLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (isLoadingRewardAds) {
                        CircularProgressIndicator(
                            color = surfaceLight,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_reward_ads),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = surfaceLight
                        )
                    }

                }
            }

            if (isShowPremiumButton) {
                ButtonStrokeLinear(
                    onClick = onGoPremiumClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ComponentSize.buttonHeight),
                    shape = RoundedCornerShape(Radius.lg),
                ) {
                    Text(
                        text = stringResource(R.string.ad_modal_remove_ads),
                        style = CustomTypography.bodyMediumSemiBold,
                        color = primaryContainerLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_premium_unlock),
                        modifier = Modifier
                            .size(24.dp),
                        tint = primaryContainerLight,
                        contentDescription = null,
                    )
                }
            }
        }
    }
}


@Preview(
    name = "Ad Modal - Initial",
    showBackground = true
)
@Composable
private fun PreviewAdModalInitial() {
    AdModalBottomSheet(
        previewImageUrl = "https://picsum.photos/seed/preview/400/400",
        adsWatched = 0,
        adsRequired = 2,
        onWatchAdClick = {},
        onGoPremiumClick = {},
        onDismiss = {}
    )

}

@Preview(
    name = "Ad Modal - Initial",
    showBackground = true
)
@Composable
private fun PreviewAdModalInitial2() {
    AdModalContent(
        previewImageUrl = "https://picsum.photos/seed/preview/400/400",
        adsWatched = 0,
        adsRequired = 2,
        alphaProgress = .3f,
        progress = .3f,
        isShowButtonCTA = true,
        isShowPremiumButton = true,
        onWatchAdClick = {},
        onGoPremiumClick = {},
    )

}
