package com.aisong.design_system.component.anim

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.HighlightText
import com.example.translatorappproject.presentation.components.anim.AnimationView
import com.example.translatorappproject.presentation.ext.rawClickable
import com.example.translatorappproject.presentation.theme.AppTypography
import com.example.translatorappproject.presentation.theme.onPrimaryLight
import com.example.translatorappproject.presentation.theme.surfaceVariantLight2

/**
 * Component hiá»ƒn thá»‹ tráº¡ng thÃ¡i loading vá»›i animation vÃ  2 dÃ²ng text.
 *
 * @param description Ná»™i dung cho dÃ²ng text mÃ´ táº£ (mÃ u #A3AEC7).
 * @param modifier Modifier cho layout Column bÃªn ngoÃ i.
 * @param title Ná»™i dung cho dÃ²ng text tiÃªu Ä‘á» (mÃ u tráº¯ng).
 */
@Composable
fun LoadingComponent(
    modifier: Modifier = Modifier,
    title: String?=null,
    description: String?=null,
    showSpeedUp: Boolean = false,
    onSpeedUpClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        AnimationView(
            fileRes = R.raw.loading_animation,
            modifier = Modifier
                .padding(bottom = 24.dp)
                .size(60.dp),
            isPlaying = true
        )
        title?.let {
            Text(
                text = title,
                style = AppTypography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = onPrimaryLight,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        description?.let {
            Text(
                text = description,
                style = AppTypography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                ),
                color = surfaceVariantLight2,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showSpeedUp) {
            HighlightText(
                text = stringResource(R.string.loading_speedup),
                style = AppTypography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier
                    .padding(top = 12.dp)
                    .rawClickable(onClick = onSpeedUpClick)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun LoadingStateComponentPreview() {
    LoadingComponent(
        description = "Bringing your track into Hugoâ€”just a moment.",
        title = "Importing your song"
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun LoadingStateComponentSpeedUpPreview() {
    LoadingComponent(
        description = "Bringing your track into Hugoâ€”just a moment.",
        title = "Importing your song",
        showSpeedUp = true
    )
}