package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.colorGradient
import com.example.translatorappproject.presentation.theme.primaryLight
import com.example.translatorappproject.presentation.theme.surfaceVariantLight

@Composable
fun ButtonLinear(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    shape: Shape = RectangleShape,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clickable(
                onClick = onClick
            )
            .clip(shape = shape)
            .border(
                width = 1.dp,
                color = primaryLight,
                shape = shape
            )
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bg_action_square),
            contentScale = ContentScale.FillBounds,
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}
@Composable
fun ButtonNormalDisable(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    shape: Shape = RectangleShape,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(color = surfaceVariantLight, shape = shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}
@Composable
fun ButtonNormal(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    shape: Shape = RectangleShape,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clickable(
                onClick = onClick
            )
            .clip(shape = shape)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bg_action_square),
            contentScale = ContentScale.FillBounds,
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}

@Composable
fun ButtonStrokeLinear(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    shape: Shape = RectangleShape,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clickable(
                onClick = onClick
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(colorGradient),
                shape = shape
            )
    ) {
        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}

@Preview
@Composable
fun PreviewButtonLinear() {
    ButtonLinear(
        Modifier
            .fillMaxWidth()
            .height(36.dp), shape = RoundedCornerShape(16.dp)
    ) {
        Text(modifier = Modifier, text = "Hello")
    }
}
@Preview
@Composable
fun PreviewButtonNormal() {
    ButtonNormal(
        Modifier
            .fillMaxWidth()
            .height(36.dp), shape = RoundedCornerShape(16.dp)
    ) {
        Text(modifier = Modifier, text = "Hello")
    }
}
@Preview
@Composable
fun PreviewButtonNormalDisable() {
    ButtonNormalDisable(
        Modifier
            .fillMaxWidth()
            .height(36.dp), shape = RoundedCornerShape(16.dp)
    ) {
        Text(modifier = Modifier, text = "Hello")
    }
}
@Preview
@Composable
fun PreviewButtonStrokeLinear() {
    ButtonStrokeLinear(
        Modifier
            .fillMaxWidth()
            .height(36.dp), shape = RoundedCornerShape(16.dp)
    ) {
        Text(text = "Hello")
    }
}