package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.ComponentSize
import com.example.translatorappproject.presentation.theme.CustomTypography
import com.example.translatorappproject.presentation.theme.surfaceLight
import com.example.translatorappproject.presentation.theme.surfaceVariantLight
import com.example.translatorappproject.presentation.theme.tertiaryContainerLight

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val buttonEnable = enabled && !isLoading

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ComponentSize.buttonHeight)
            .background(color = surfaceVariantLight, shape = RoundedCornerShape(15.dp))
            .clickable(enabled = buttonEnable, onClick = onClick)
    ) {
        if (buttonEnable) {
            Image(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(15.dp)),
                painter = painterResource(R.drawable.ic_bg_action_square),
                contentScale = ContentScale.FillBounds,
                contentDescription = null
            )
        }
        Text(
            modifier = Modifier.align(Alignment.Center),
            text = if (isLoading) "Loading..." else text,
            style = CustomTypography.bodyLargeSemiBold,
            textAlign = TextAlign.Center,
            color = if (buttonEnable) surfaceLight else tertiaryContainerLight
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun Preview() {
    PrimaryButton(
        text = "Generate", onClick = {}
    )

}
