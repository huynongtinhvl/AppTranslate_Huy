package com.example.translatorappproject.presentation.feature.conversation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.domain.model.ConversationItem
import com.example.translatorappproject.domain.model.ConversationType
import com.example.translatorappproject.presentation.components.VolumeButton
import com.example.translatorappproject.presentation.theme.TranslatorDefaultBox
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTxtSrc
import com.example.translatorappproject.presentation.theme.TranslatorTxtTarget

@Composable
fun ConversationMessageCard(
    item: ConversationItem,
    onPlay: (isSrcSide: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false
) {
    val isSrcOrigin = item.type == ConversationType.SRC

    Box(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .align(if (isSrcOrigin) Alignment.CenterStart else Alignment.CenterEnd)
                .fillMaxWidth(0.85f),
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isSrcOrigin) 4.dp else 12.dp,
                bottomEnd = if (isSrcOrigin) 12.dp else 4.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isSrcOrigin) {
                    TranslatorDefaultBox
                } else {
                    TranslatorPrimary.copy(alpha = 0.1f)
                }
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.contentSrc,
                    color = TranslatorTxtSrc,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(thickness = 0.5.dp, color = TranslatorHintText)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.contentTarget,
                    color = TranslatorTxtTarget,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VolumeButton(
                        isPlaying = isPlaying,
                        onClick = { onPlay(true) },
                        tint = TranslatorTxtSrc
                    )
                    Spacer(Modifier.weight(1f))
                    VolumeButton(
                        isPlaying = isPlaying,
                        onClick = { onPlay(false) },
                        tint = TranslatorTxtTarget
                    )
                }
            }
        }
    }
}
