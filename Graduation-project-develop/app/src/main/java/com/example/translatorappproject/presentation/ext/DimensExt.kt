package com.example.translatorappproject.presentation.ext

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset

@Composable
fun DpOffset.toIntOffset(): IntOffset {
    val density = LocalDensity.current
    return with(density) {
        IntOffset(x.roundToPx(), y.roundToPx())
    }
}