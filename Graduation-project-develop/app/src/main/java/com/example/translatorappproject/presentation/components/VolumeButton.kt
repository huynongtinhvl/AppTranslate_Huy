package com.example.translatorappproject.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.TranslatorOrangeAccent
import com.example.translatorappproject.presentation.theme.TranslatorPrimary

@Composable
fun VolumeButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TranslatorPrimary
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_volume),
            contentDescription = stringResource(R.string.action_listen),
            tint = if (isPlaying) TranslatorOrangeAccent else tint
        )
    }
}
