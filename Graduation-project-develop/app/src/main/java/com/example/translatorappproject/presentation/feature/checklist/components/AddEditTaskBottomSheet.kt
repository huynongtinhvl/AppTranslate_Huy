package com.example.translatorappproject.presentation.feature.checklist.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.model.TaskPriority
import com.example.translatorappproject.presentation.theme.Primary
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorOrangeAccent
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTextPrimary
import com.example.translatorappproject.presentation.theme.errorLight
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskBottomSheet(
    editingTask: ChecklistTask?,
    categories: List<ChecklistCategory>,
    onSave: (title: String, description: String, categoryId: Long?, dueDateTime: Long?, priority: TaskPriority, hasReminder: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var title by remember(editingTask?.id) { mutableStateOf(editingTask?.title ?: "") }
    var description by remember(editingTask?.id) { mutableStateOf(editingTask?.description ?: "") }
    var selectedCategoryId by remember(editingTask?.id) { mutableStateOf(editingTask?.categoryId) }
    var selectedPriority by remember(editingTask?.id) { mutableStateOf(editingTask?.priority ?: TaskPriority.MEDIUM) }
    var hasReminder by remember(editingTask?.id) { mutableStateOf(editingTask?.hasReminder ?: false) }
    var dueDateTime by remember(editingTask?.id) { mutableStateOf(editingTask?.dueDateTime) }
    var titleError by remember { mutableStateOf(false) }

    fun showDateTimePicker() {
        val cal = Calendar.getInstance().apply {
            dueDateTime?.let { timeInMillis = it }
        }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        cal.set(year, month, day, hour, minute, 0)
                        cal.set(Calendar.MILLISECOND, 0)
                        dueDateTime = cal.timeInMillis
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFD5D5D5))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                }
        ) {
            Text(
                text = if (editingTask != null) "Edit Task" else "Add Task",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TranslatorPrimary,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Title *") },
                isError = titleError,
                supportingText = if (titleError) {{ Text("Title is required") }} else null,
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
                ),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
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
                ),
                minLines = 2,
                maxLines = 4
            )

            if (categories.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "List",
                    fontSize = 13.sp,
                    color = TranslatorHintText,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { selectedCategoryId = null },
                            label = { Text("None") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TranslatorPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TranslatorPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("🔔 Reminder", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Notify at the due time",
                        fontSize = 12.sp,
                        color = TranslatorHintText
                    )
                }
                Switch(
                    checked = hasReminder,
                    onCheckedChange = { on ->
                        hasReminder = on
                        if (!on) dueDateTime = null
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = TranslatorPrimary
                    )
                )
            }

            if (hasReminder) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Due Date & Time",
                    fontSize = 13.sp,
                    color = TranslatorHintText,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDateTimePicker() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TranslatorPrimary),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (dueDateTime != null) TranslatorPrimary else Color(0xFFCECECE)
                        )
                    ) {
                        Text(
                            text = dueDateTime?.let { formatDT(it) } ?: "Pick date & time",
                            fontSize = 13.sp
                        )
                    }
                    if (dueDateTime != null) {
                        TextButton(onClick = { dueDateTime = null }) {
                            Text("Clear", color = errorLight, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Priority",
                fontSize = 13.sp,
                color = TranslatorHintText,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { priority ->
                    val isSelected = selectedPriority == priority
                    val accentColor = when (priority) {
                        TaskPriority.HIGH -> errorLight
                        TaskPriority.MEDIUM -> TranslatorOrangeAccent
                        TaskPriority.LOW -> Primary
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedPriority = priority },
                        label = {
                            Text(
                                text = when (priority) {
                                    TaskPriority.HIGH -> "🔴 High"
                                    TaskPriority.MEDIUM -> "🟠 Med"
                                    TaskPriority.LOW -> "🔵 Low"
                                },
                                fontSize = 13.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.15f),
                            selectedLabelColor = accentColor
                        )
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (title.isBlank()) { titleError = true; return@Button }
                    onSave(title.trim(), description.trim(), selectedCategoryId, dueDateTime, selectedPriority, hasReminder)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TranslatorPrimary)
            ) {
                Text(
                    text = if (editingTask != null) "Update Task" else "Save Task",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

private fun formatDT(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy  h:mm a", Locale.getDefault()).format(Date(millis))
