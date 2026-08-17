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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.ButtonNormal
import com.example.translatorappproject.presentation.components.ButtonStrokeLinear
import com.example.translatorappproject.presentation.components.HideSystemBarsInDialog
import com.example.translatorappproject.presentation.theme.AppTheme
import com.example.translatorappproject.presentation.theme.ComponentSize
import com.example.translatorappproject.presentation.theme.CustomTypography
import com.example.translatorappproject.presentation.theme.bgBottomSheet
import com.example.translatorappproject.presentation.theme.onPrimaryLight
import com.example.translatorappproject.presentation.theme.onTertiaryLight
import com.example.translatorappproject.presentation.theme.primaryContainerLight
import com.example.translatorappproject.presentation.theme.surfaceLight

// hiện khi runtime perm bị denied vĩnh viễn, dẫn user vào Settings
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedPermissionBottomSheet(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    onAllowAccept: () -> Unit = {},
    onReject: () -> Unit = {},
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
            NeedPermissionContent(
                modifier = modifier,
                title = title,
                description = description,
                onAllowAccept = onAllowAccept,
                onReject = onReject
            )
        }
    }
}

@Composable
fun NeedPermissionContent(
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    onAllowAccept: () -> Unit = {},
    onReject: () -> Unit = {},
) {
    val resolvedTitle = title ?: stringResource(R.string.permission_need_photos_title)
    val resolvedDescription = description ?: stringResource(R.string.permission_need_photos_description)

    Column(
        modifier = Modifier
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
                .background(onTertiaryLight)
        )
        Text(
            text = resolvedTitle,
            style = CustomTypography.titleMedium,
            color = onPrimaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp)
        )

        AsyncImage(
            model = R.drawable.needper,
            contentDescription = null,
            modifier = Modifier
                .size(200.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(4.dp))

        Text(
            text = resolvedDescription,
            style = CustomTypography.bodyMediumMedium,
            color = onTertiaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(Modifier.height(24.dp))
        ButtonNormal(
            onClick = onAllowAccept,
            modifier = Modifier
                .fillMaxWidth()
                .height(ComponentSize.buttonHeight),
            shape = RoundedCornerShape(15.dp),
        ) {

            Text(
                text = stringResource(R.string.permission_allow_accept),
                style = CustomTypography.bodyMediumSemiBold,
                color = surfaceLight,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_check_round),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = surfaceLight
            )

        }

        Spacer(modifier = Modifier.height(8.dp))

        ButtonStrokeLinear(
            onClick = onReject,
            modifier = Modifier
                .fillMaxWidth()
                .height(ComponentSize.buttonHeight),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = stringResource(R.string.permission_reject),
                style = CustomTypography.bodyMediumSemiBold,
                color = primaryContainerLight,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Preview
@Composable
private fun NeedPermissionBottomSheetPreview() {
    AppTheme {
        NeedPermissionBottomSheet(isVisible = true)
    }
}

@Preview(showBackground = true)
@Composable
private fun NeedPermissionBottomSheetPreview2() {
    AppTheme {
        NeedPermissionContent()
    }
}
