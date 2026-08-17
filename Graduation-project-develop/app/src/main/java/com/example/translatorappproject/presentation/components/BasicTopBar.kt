package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.AppTheme
import com.example.translatorappproject.presentation.theme.CustomTypography

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BasicTopBar(
    modifier: Modifier = Modifier,
    title: String = "App Name",
    onBackClick: () -> Unit = {},
) {
    Box(modifier = modifier) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(
                            onClick = onBackClick
                        ),
                    tint = Color.White,
                    contentDescription = null
                )
                Text(
                    text = title,
                    color = Color.White,
                    style = CustomTypography.titleSmall,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

    }

}


@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun PreviewBasicFeatureCard() {
    AppTheme() {
        Column() {
            BasicTopBar { }
        }
    }

}

