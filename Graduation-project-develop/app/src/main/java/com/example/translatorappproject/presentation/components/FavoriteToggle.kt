package com.example.translatorappproject.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.TranslatorOrangeAccent
import com.example.translatorappproject.presentation.theme.TranslatorPrimary

@Composable
fun FavoriteToggle(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(
                if (isFavorite) R.drawable.ic_favorite_enable else R.drawable.ic_favorite_disable
            ),
            contentDescription = null,
            tint = if (isFavorite) TranslatorOrangeAccent else TranslatorPrimary
        )
    }
}
