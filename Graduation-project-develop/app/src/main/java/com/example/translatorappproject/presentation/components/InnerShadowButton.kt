package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.AppTheme
import com.example.translatorappproject.presentation.theme.primaryLight

@Composable
fun InnerShadowButton(modifier: Modifier = Modifier, text: String, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                color = primaryLight,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bg_try_now),
            contentScale = ContentScale.FillBounds,
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = Color.White
            ))
    }
}

@Preview(showBackground = true)
@Composable
private fun InnerShadowButtonPreview() {
    AppTheme() {
        InnerShadowButton(
            text = "Button Text",
            onClick = {}
        )
    }
}