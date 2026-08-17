package com.example.translatorappproject.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.presentation.ext.linearGradientByAngle
import com.example.translatorappproject.presentation.theme.ComponentSize
import com.example.translatorappproject.presentation.theme.CustomTypography
import com.example.translatorappproject.presentation.theme.colorBgCardTrans
import com.example.translatorappproject.presentation.theme.colorBorderGradient
import com.example.translatorappproject.presentation.theme.onPrimaryLight
import com.example.translatorappproject.presentation.theme.primaryLight
import com.example.translatorappproject.presentation.theme.tertiaryLight
import com.example.translatorappproject.presentation.theme.textPlaceholder

@Composable
fun PromptTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Prompt",
    placeholder: String = "What do you have in mind?",
    maxLength: Int = 300,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = CustomTypography.bodyLargeMedium,
                color = primaryLight
            )
            Text(
                text = "${value.length}/$maxLength",
                style = CustomTypography.bodySmallRegular,
                color = tertiaryLight
            )
        }

        BasicTextField(
            value = value,
            onValueChange = { newValue ->
                if (newValue.length <= maxLength) {
                    onValueChange(newValue)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(ComponentSize.textAreaHeight)
                .border(
                width = 1.dp,
                brush = Brush.linearGradientByAngle(
                    colors = colorBorderGradient,
                    angleInDegrees = 50f
                ),
                shape = RoundedCornerShape(12.dp)
            ).background(color = colorBgCardTrans, shape = RoundedCornerShape(12.dp))
                .padding(12.dp),
            textStyle = CustomTypography.bodyMediumRegular.copy(
                color = onPrimaryLight,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            enabled = enabled,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = CustomTypography.bodyMediumRegular,
                            color = textPlaceholder
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun Preview() {
    PromptTextField(value = "", onValueChange = {})
}