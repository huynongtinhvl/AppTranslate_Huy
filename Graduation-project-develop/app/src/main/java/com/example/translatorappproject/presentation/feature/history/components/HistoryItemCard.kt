package com.example.translatorappproject.presentation.feature.history.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.domain.model.HistoryItem
import com.example.translatorappproject.presentation.components.FavoriteToggle
import com.example.translatorappproject.presentation.theme.TranslatorDefaultBox
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorTxtSrc
import com.example.translatorappproject.presentation.theme.TranslatorTxtTarget

@Composable
fun HistoryItemCard(
    item: HistoryItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TranslatorDefaultBox),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${item.srcLanguage} → ${item.targetLanguage}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TranslatorHintText,
                    modifier = Modifier.weight(1f)
                )
                FavoriteToggle(isFavorite = item.isFavorite, onClick = onToggleFavorite)
            }
            Text(
                text = item.inputText,
                style = MaterialTheme.typography.bodyMedium,
                color = TranslatorTxtSrc,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.outputText,
                style = MaterialTheme.typography.bodyMedium,
                color = TranslatorTxtTarget,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
