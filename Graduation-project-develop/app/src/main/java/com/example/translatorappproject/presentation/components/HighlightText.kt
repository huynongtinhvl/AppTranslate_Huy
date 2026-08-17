package com.example.translatorappproject.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.translatorappproject.presentation.theme.primaryLight

val DefaultTextGradient: Brush
    @Composable get() = Brush.linearGradient(
        start = Offset(0f, 0f),
        end = Offset(200f, 0f)
    )
@Composable
fun HighlightText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    gradient: Brush = DefaultTextGradient,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(
        text = text,
        style = style.copy(color = primaryLight),
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewHighlightText() {
    HighlightText(
        text = "HUGO ",
        style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp)
    )
}