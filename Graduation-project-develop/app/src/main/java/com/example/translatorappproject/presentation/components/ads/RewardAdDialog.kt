package com.example.translatorappproject.presentation.components.ads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import java.util.concurrent.TimeUnit

@Composable
fun RewardAdDialog(
    isLoading: Boolean,
    isAdsBlocked: Boolean,
    remainingMs: Long,
    watchedCount: Int,
    requiredCount: Int,
    blockDays: Int,
    onWatchAds: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isLoading,
            dismissOnClickOutside = !isLoading,
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val iconBg   = if (isAdsBlocked) Color(0xFFE8F5E9) else Color(0xFFFFF8E1)
            val iconTint = if (isAdsBlocked) Color(0xFF4CAF50) else Color(0xFFFFC107)

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_badge_premium),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = iconTint,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isAdsBlocked) {
                Text(
                    text = "Ads Removed ✓",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF212121),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))

                val hours = TimeUnit.MILLISECONDS.toHours(remainingMs)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(remainingMs) % 60
                val remaining = if (hours > 0) "${hours}h ${minutes}m remaining" else "${minutes}m remaining"
                Text(
                    text = "Ads are blocked.\n$remaining",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF757575),
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                WatchAdButton(
                    isLoading = isLoading,
                    label = "Watch Ad Again",
                    onClick = onWatchAds,
                )

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, enabled = !isLoading) {
                    Text(text = "Close", color = Color(0xFF9E9E9E))
                }

            } else {
                Text(
                    text = "Remove Ads",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF212121),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))

                val daysLabel = "$blockDays day${if (blockDays > 1) "s" else ""}"
                val desc = if (requiredCount <= 1) {
                    "Watch a short ad to remove ads\nfor $daysLabel"
                } else {
                    "Watch $requiredCount short ads to remove ads\nfor $daysLabel"
                }
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF757575),
                    textAlign = TextAlign.Center,
                )

                if (requiredCount > 1) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(requiredCount) { index ->
                            val filled = index < watchedCount
                            Box(
                                modifier = Modifier
                                    .size(if (filled) 12.dp else 9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) TranslatorPrimary else Color(0xFFE0E0E0)
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val watchLabel = if (requiredCount > 1) {
                    "Watch Ad ($watchedCount/$requiredCount)"
                } else {
                    "Watch Ad"
                }
                WatchAdButton(
                    isLoading = isLoading,
                    label = watchLabel,
                    onClick = onWatchAds,
                )

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, enabled = !isLoading) {
                    Text(text = "Maybe Later", color = Color(0xFF9E9E9E))
                }
            }
        }
    }
}

@Composable
private fun WatchAdButton(
    isLoading: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = { if (!isLoading) onClick() },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TranslatorPrimary),
        shape = RoundedCornerShape(14.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Loading Ad…",
                style = MaterialTheme.typography.labelLarge,
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_badge_premium),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
