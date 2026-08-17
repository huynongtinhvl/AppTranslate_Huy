package com.example.translatorappproject.utils.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.anim.AnimationView
import com.example.translatorappproject.presentation.theme.AppTypography
import com.example.translatorappproject.presentation.theme.toastTextColor

@Composable
fun AppToast(
    toastData: ToastData,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(toastData.variant.mainBgColor ?: Color.Transparent)
            .padding(start = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(toastData.variant.bgColor)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        ToastIcon(variant = toastData.variant)

        Spacer(modifier = Modifier.width(12.dp))

        val messageText = when (val msg = toastData.message) {
            is ToastMessage.Text -> msg.value
            is ToastMessage.Resource -> stringResource(msg.value)
        }
        Text(
            text = messageText,
            style = AppTypography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp
            ),
            color = toastTextColor,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))
    }
}

@Composable
private fun ToastIcon(variant: ToastVariant) {
    if (variant == ToastVariant.LOADING) {
        AnimationView(
            fileRes = R.raw.loading_animation,
            modifier = Modifier
                .size(20.dp),
            isPlaying = true
        )
    } else {
        variant.iconRes?.let { iconRes ->
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AnimatedToast(
    toastData: ToastData?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // auto-dismiss trừ LOADING
    LaunchedEffect(toastData) {
        if (toastData != null && toastData.variant != ToastVariant.LOADING) {
            delay(toastData.duration)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = toastData != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        toastData?.let {
            AppToast(
                toastData = it,
                onDismiss = onDismiss
            )
        }
    }
}

@Preview
@Composable
fun AppToastPreview() {
    AppToast(
        toastData = ToastData(
            message = ToastMessage.Text("This is a success toast message!"),
            variant = ToastVariant.SUCCESS
        ),
        onDismiss = {}
    )
}
