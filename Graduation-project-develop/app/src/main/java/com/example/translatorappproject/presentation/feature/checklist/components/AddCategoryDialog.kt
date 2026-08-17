package com.example.translatorappproject.presentation.feature.checklist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTextPrimary

private val categoryColors = listOf(
    "#003366", "#FF6600", "#239EAB", "#FF5C71",
    "#10B981", "#612BCE", "#FAA11B", "#1E6000"
)

@Composable
fun AddCategoryDialog(
    onSave: (name: String, colorHex: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(categoryColors[0]) }
    var nameError by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text("New List", fontWeight = FontWeight.Bold, color = TranslatorPrimary)
        },
        text = {
            Column(
                modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                }
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("List name") },
                    isError = nameError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TranslatorPrimary,
                        unfocusedBorderColor = Color(0xFFCECECE),
                        focusedLabelColor = TranslatorPrimary,
                        unfocusedLabelColor = TranslatorHintText,
                        focusedTextColor = TranslatorTextPrimary,
                        unfocusedTextColor = TranslatorTextPrimary,
                        cursorColor = TranslatorPrimary
                    )
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Color",
                    fontSize = MaterialTheme.typography.labelMedium.fontSize,
                    color = Color(0xFF4C4C4C)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryColors.forEach { hex ->
                        val color = try {
                            Color(android.graphics.Color.parseColor(hex))
                        } catch (e: Exception) { TranslatorPrimary }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selectedColor == hex)
                                        Modifier.border(3.dp, Color(0xFF0A0A0A), CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) { nameError = true; return@Button }
                    onSave(name.trim(), selectedColor)
                },
                colors = ButtonDefaults.buttonColors(containerColor = TranslatorPrimary),
                shape = RoundedCornerShape(8.dp)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TranslatorPrimary)
            }
        }
    )
}
