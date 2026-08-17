package com.example.translatorappproject.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.translatorappproject.presentation.theme.AppTypography
import com.example.translatorappproject.presentation.theme.onBackgroundLight
import com.example.translatorappproject.presentation.theme.primaryLight

@Composable
fun HighlightTextWithAppend(
    text: String,
    highlights: List<String>,
    modifier: Modifier = Modifier,
    gradient: Brush = Brush.linearGradient(
        colors = listOf(
            primaryLight,
            primaryLight
        )
    ),
    normalStyle: TextStyle = AppTypography.bodyMedium.copy(
        color = onBackgroundLight
    ),
    highlightStyle: TextStyle = normalStyle,
    textAlign: TextAlign = TextAlign.Center
) {
    val regex = highlights.joinToString("|") { Regex.escape(it) }.toRegex(RegexOption.IGNORE_CASE)

    val annotatedString = buildAnnotatedString {
        var lastIndex = 0

        regex.findAll(text).forEach { match ->
            val start = match.range.first
            val end = match.range.last + 1

            // phần trước highlight
            withStyle(SpanStyle(color = normalStyle.color)) {
                append(text.substring(lastIndex, start))
            }

            // phần highlight (gradient + style riêng)
            withStyle(
                SpanStyle(
                    brush = gradient,
                    fontSize = highlightStyle.fontSize,
                    fontWeight = highlightStyle.fontWeight,
                    letterSpacing = highlightStyle.letterSpacing,
                    fontStyle = highlightStyle.fontStyle,
                    fontFamily = highlightStyle.fontFamily
                )
            ) {
                append(text.substring(start, end))
            }

            lastIndex = end
        }

        // phần còn lại
        if (lastIndex < text.length) {
            withStyle(SpanStyle(color = normalStyle.color)) {
                append(text.substring(lastIndex))
            }
        }
    }

    Text(
        text = annotatedString,
        style = normalStyle.copy(color = Color.Unspecified), // tránh override màu inline
        textAlign = textAlign,
        modifier = modifier
    )
}



@Preview(showBackground = true)
@Composable
fun PreviewHighlightTextGradient() {
    HighlightTextWithAppend(
        text = "Your thumbnail just came to life âœ¨. Hit Apply to make it yours â€“ or Go Premium for unlimited creative freedom.",
        highlights = listOf("Go Premium", "Apply"),
        gradient = Brush.linearGradient(
            colors = listOf(Color(0xFFFF6FD8), Color(0xFF3813C2))
        ),
        normalStyle = TextStyle(fontSize = 15.sp, lineHeight = 20.sp)
    )
}