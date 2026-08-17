package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.translatorappproject.R

@Composable
fun BaseContainerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.clip(shape = shape)) {
        Image(
            modifier = modifier.fillMaxSize(),
            painter = painterResource(R.drawable.img_bg_base),
            contentDescription = null,
            contentScale = ContentScale.FillBounds
        )
        content()
    }
}