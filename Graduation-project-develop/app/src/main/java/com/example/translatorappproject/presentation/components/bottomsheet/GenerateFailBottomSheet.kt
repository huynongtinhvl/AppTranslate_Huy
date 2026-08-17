package com.example.translatorappproject.presentation.components.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.ButtonNormal
import com.example.translatorappproject.presentation.components.ButtonStrokeLinear
import com.example.translatorappproject.presentation.components.HideSystemBarsInDialog
import com.example.translatorappproject.presentation.theme.ComponentSize
import com.example.translatorappproject.presentation.theme.CustomTypography
import com.example.translatorappproject.presentation.theme.bgBottomSheet
import com.example.translatorappproject.presentation.theme.onPrimaryLight
import com.example.translatorappproject.presentation.theme.onTertiaryLight
import com.example.translatorappproject.presentation.theme.primaryContainerLight
import com.example.translatorappproject.presentation.theme.surfaceLight
import com.skydoves.cloudy.cloudy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateFailBottomSheet(
    isVisible: Boolean,
    imageUrl: String,
    modifier: Modifier = Modifier,
    onTryAgainClick: () -> Unit = {},
    onGoBack: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    if (isVisible) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = bgBottomSheet,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            dragHandle = null,
            modifier = modifier
        ) {

            HideSystemBarsInDialog()
            GenerateFailMainContent(
                imageUrl = imageUrl,
                modifier = modifier,
                onTryAgainClick = onTryAgainClick,
                onGoBack = onGoBack
            )
        }

    }
}

@Composable
fun GenerateFailMainContent(
    imageUrl: String,
    modifier: Modifier = Modifier,
    onTryAgainClick: () -> Unit = {},
    onGoBack: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(color = bgBottomSheet)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(top = 10.dp, bottom = 6.dp)
                .size(width = 80.dp, height = 4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color = onTertiaryLight)
        )

        Text(
            text = stringResource(R.string.bottomsheet_generate_fail_title),
            style = CustomTypography.titleMedium,
            color = onPrimaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp, bottom = 12.dp)
        )

        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = null,
            placeholder = painterResource(id = R.drawable.img_generate_error),
            error = painterResource(id = R.drawable.img_generate_error),
            modifier = Modifier
                .size(209.dp)
                .clip(RoundedCornerShape(16.dp))
                .cloudy(50),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.bottomsheet_generate_fail_content),
            style = CustomTypography.bodyMediumMedium,
            color = onTertiaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        ButtonNormal(
            onClick = onTryAgainClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(ComponentSize.buttonHeight),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                text = stringResource(R.string.try_again),
                style = CustomTypography.bodyMediumSemiBold,
                color = surfaceLight,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                painter = painterResource(R.drawable.ic_refresh_outline),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = surfaceLight,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        ButtonStrokeLinear(
            onClick = onGoBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(ComponentSize.buttonHeight),
            shape = RoundedCornerShape(15.dp),
        ) {
            Text(
                text = stringResource(R.string.go_back),
                style = CustomTypography.bodyMediumSemiBold,
                color = primaryContainerLight,
            )
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Preview
@Composable
fun GenerateFailBottomSheetPreview() {
    GenerateFailBottomSheet(isVisible = true, imageUrl = "")
}

@Preview(showBackground = true)
@Composable
fun GenerateFailBottomSheetPreview2() {
    GenerateFailMainContent(imageUrl = "")
}