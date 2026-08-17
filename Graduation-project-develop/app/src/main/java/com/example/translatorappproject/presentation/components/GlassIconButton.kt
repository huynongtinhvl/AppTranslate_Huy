package com.example.translatorappproject.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.featureCardStroke
import com.example.translatorappproject.presentation.theme.glassIconGradient
import com.example.translatorappproject.presentation.theme.glassIconStroke
import com.example.translatorappproject.presentation.theme.onPrimaryLight

@Composable
fun GlassIconButton(
    enabled: Boolean = true,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        enabled = enabled,
        onClick = onClick,
        shape = CircleShape,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(
                    width = (0.4).dp,
                    brush = Brush.linearGradient(
                        colors = glassIconStroke
                    ),
                    shape = CircleShape
                )
                .background(
                    brush = Brush.linearGradient(
                        colors = glassIconGradient
                    ),
                    alpha = 0.25f
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = onPrimaryLight,
            )
        }
    }
}

@Preview
@Composable
private fun GlassIconPreview() {
    Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
        GlassIconButton(
            iconRes = R.drawable.ic_home_settings,
            onClick = {  },
            modifier = Modifier.size(36.dp)
        )
    }
}