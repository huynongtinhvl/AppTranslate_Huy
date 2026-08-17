package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.translatorappproject.presentation.ext.linearGradientByAngle
import com.example.translatorappproject.presentation.theme.colorBorderGradient

@Composable
fun CardLinear(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    shape: Shape = RectangleShape,
    paddingValues: PaddingValues = PaddingValues(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clickable(
                onClick = onClick
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradientByAngle(
                    colors = colorBorderGradient,
                    angleInDegrees = 50f
                ),
                shape = shape)
            .clip(shape = shape)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bg_action_square),
            contentScale = ContentScale.FillBounds,
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
        Column(
            Modifier
                .wrapContentSize()
                .padding(paddingValues = paddingValues),
        ) {
            content()
        }
    }
}



@Preview
@Composable
fun PreviewCardLinear() {
    CardLinear(
        Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(modifier = Modifier, text = "Hello")
        Text(modifier = Modifier, text = "Hello")
        Text(modifier = Modifier, text = "Hello")
        Text(modifier = Modifier, text = "Hello")
        Text(modifier = Modifier, text = "Hello")
        Text(modifier = Modifier, text = "Hello")
        Text(modifier = Modifier, text = "Hello")
    }
}
