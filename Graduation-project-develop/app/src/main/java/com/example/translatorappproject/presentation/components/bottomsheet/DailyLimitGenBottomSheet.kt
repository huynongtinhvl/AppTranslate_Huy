package com.example.translatorappproject.presentation.components.bottomsheet

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.ButtonNormal
import com.example.translatorappproject.presentation.components.ButtonStrokeLinear
import com.example.translatorappproject.presentation.components.HideSystemBarsInDialog
import com.example.translatorappproject.presentation.theme.AppTheme
import com.example.translatorappproject.presentation.theme.ComponentSize
import com.example.translatorappproject.presentation.theme.CustomTypography
import com.example.translatorappproject.presentation.theme.Radius
import com.example.translatorappproject.presentation.theme.bgBottomSheet
import com.example.translatorappproject.presentation.theme.onPrimaryLight
import com.example.translatorappproject.presentation.theme.onTertiaryLight
import com.example.translatorappproject.presentation.theme.primaryContainerLight
import com.example.translatorappproject.presentation.theme.progressBackground
import com.example.translatorappproject.presentation.theme.surfaceLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyLimitGenBottomSheet(
    previewImageUrl: String?,
    isVisible: Boolean,
    isShowPremiumButton: Boolean = false,
    modifier: Modifier = Modifier,
    onAllowAccept: () -> Unit = {},
    onReject: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    if (isVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val progress = remember { Animatable(0f) }
        val alphaProgress = remember { Animatable(0f) }
        val targetProgress = .7f

        LaunchedEffect(Unit) {
            progress.animateTo(
                targetValue = targetProgress,
                animationSpec = tween(durationMillis = 3000, easing = LinearEasing)
            )
            alphaProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = LinearEasing)
            )
        }

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = bgBottomSheet,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = Radius.xxl, topEnd = Radius.xxl),
            dragHandle = { DailyLimitDragHandle() },
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            modifier = modifier
        ) {
            HideSystemBarsInDialog()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = bgBottomSheet)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.daily_limit_title),
                    style = CustomTypography.titleMedium,
                    color = onPrimaryLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 14.dp, start = 16.dp, end = 16.dp)
                )

                Spacer(Modifier.height(12.dp))

                if (previewImageUrl != null) {
                    BlurredPreviewImage(imageUrl = previewImageUrl)
                } else {
                    Box(
                        modifier = Modifier
                            .size(208.dp)
                            .clip(RoundedCornerShape(Radius.md))
                            .background(surfaceLight)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                DailyLimitProgressSection(
                    progress = progress.value,
                    alphaProgress = alphaProgress.value,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.daily_limit_description),
                    style = CustomTypography.bodyMediumMedium,
                    color = onTertiaryLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(Modifier.height(16.dp))

                if (isShowPremiumButton) {
                    ButtonNormal(
                        onClick = onAllowAccept,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ComponentSize.buttonHeight)
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(Radius.lg),
                    ) {
                        Text(
                            text = stringResource(R.string.ad_modal_remove_ads),
                            style = CustomTypography.bodyMediumSemiBold,
                            color = surfaceLight,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_premium_unlock),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = surfaceLight
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                ButtonStrokeLinear(
                    onClick = onReject,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ComponentSize.buttonHeight)
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(Radius.lg),
                ) {
                    Text(
                        text = stringResource(R.string.txt_back_to_home),
                        style = CustomTypography.bodyMediumSemiBold,
                        color = primaryContainerLight,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyLimitDragHandle() {
    Box(
        modifier = Modifier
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
private fun DailyLimitProgressSection(
    progress: Float,
    alphaProgress: Float,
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
                    .graphicsLayer { alpha = alphaProgress }
                    .fillMaxHeight()
                    .align(Alignment.BottomEnd)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(
                        color = primaryContainerLight,
                        shape = RoundedCornerShape(Radius.xs)
                    )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            modifier = Modifier.padding(end = 12.dp),
            text = stringResource(R.string.ad_modal_unlock_now),
            style = CustomTypography.bodySmallSemiBold.copy(
                color = primaryContainerLight,
            )
        )
    }
}

@Preview
@Composable
private fun LimitGenBottomSheetPreview() {
    AppTheme {
        DailyLimitGenBottomSheet(
            isVisible = true,
            isShowPremiumButton = true,
            previewImageUrl = "https://hoanghamobile.com/tin-tuc/wp-content/uploads/2024/11/tai-hinh-nen-dep-mien-phi.jpg"
        )
    }
}
