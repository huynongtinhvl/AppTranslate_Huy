package com.example.translatorappproject.presentation.feature.checklist

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.presentation.feature.checklist.components.AddCategoryDialog
import com.example.translatorappproject.presentation.feature.checklist.components.AddEditTaskBottomSheet
import com.example.translatorappproject.presentation.feature.checklist.components.TaskItem
import com.example.translatorappproject.presentation.theme.TranslatorOrangeAccent
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.homeBackground
import com.example.translatorappproject.utils.manager.rememberNotificationPermissionRequester
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    onBack: () -> Unit,
    viewModel: ChecklistViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    // giữ params task khi đang chờ xin permission
    var pendingTaskParams by remember {
        mutableStateOf<ChecklistContract.Event.OnSaveTask?>(null)
    }

    val notificationPermission = rememberNotificationPermissionRequester(
        onGranted = {
            pendingTaskParams?.let { event ->
                viewModel.handleEvent(event)
                pendingTaskParams = null
            }
        }
    )

    var showAlarmPermissionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                ChecklistContract.Effect.NavigateBack -> onBack()
                is ChecklistContract.Effect.ShowError -> { /* handle if needed */ }
                ChecklistContract.Effect.OpenAlarmSettings -> showAlarmPermissionDialog = true
            }
        }
    }

    if (showAlarmPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showAlarmPermissionDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Allow Exact Alarms",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF003366)
                )
            },
            text = {
                Text(
                    "To receive reminders at the exact time, please go to " +
                    "Settings → Apps → Special App Access → Alarms & Reminders " +
                    "and enable it for this app.",
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAlarmPermissionDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val intent = Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003366))
                ) { Text("Open Settings") }
            },
            dismissButton = {
                TextButton(onClick = { showAlarmPermissionDialog = false }) {
                    Text("Cancel", color = Color(0xFF003366))
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(homeBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TranslatorPrimary)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.handleEvent(ChecklistContract.Event.OnBackClick) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        text = "My Tasks",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.handleEvent(ChecklistContract.Event.OnAddCategoryClick) }) {
                        Text("+ List", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                }
            }

            if (state.totalCount > 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TranslatorPrimary)
                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${state.completedCount}/${state.totalCount} completed",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                        Text(
                            "${(state.progress * 100).toInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = TranslatorOrangeAccent,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }

            if (state.categories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedCategoryId == null,
                            onClick = { viewModel.handleEvent(ChecklistContract.Event.OnCategorySelected(null)) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TranslatorPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(state.categories) { category ->
                        val catColor = try {
                            Color(android.graphics.Color.parseColor(category.colorHex))
                        } catch (e: Exception) { TranslatorPrimary }
                        FilterChip(
                            selected = state.selectedCategoryId == category.id,
                            onClick = { viewModel.handleEvent(ChecklistContract.Event.OnCategorySelected(category.id)) },
                            label = { Text(category.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = catColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = state.filterTab.ordinal,
                containerColor = Color.White,
                contentColor = TranslatorPrimary,
                indicator = { tabPositions ->
                    if (state.filterTab.ordinal < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[state.filterTab.ordinal]),
                            color = TranslatorOrangeAccent,
                            height = 3.dp
                        )
                    }
                }
            ) {
                ChecklistContract.FilterTab.entries.forEach { tab ->
                    val count = when (tab) {
                        ChecklistContract.FilterTab.ALL -> state.tasks.size
                        ChecklistContract.FilterTab.ACTIVE -> state.tasks.count { !it.isCompleted }
                        ChecklistContract.FilterTab.COMPLETED -> state.tasks.count { it.isCompleted }
                    }
                    Tab(
                        selected = state.filterTab == tab,
                        onClick = { viewModel.handleEvent(ChecklistContract.Event.OnFilterTabSelected(tab)) },
                        text = {
                            Text(
                                text = "${tab.name.lowercase().replaceFirstChar { it.uppercase() }} ($count)",
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = TranslatorPrimary)
                    }
                }
                state.filteredTasks.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📋", fontSize = 64.sp)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = when (state.filterTab) {
                                    ChecklistContract.FilterTab.ALL -> "No tasks yet"
                                    ChecklistContract.FilterTab.ACTIVE -> "No active tasks"
                                    ChecklistContract.FilterTab.COMPLETED -> "No completed tasks"
                                },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0A0A0A)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Tap + to add your first task",
                                fontSize = 14.sp,
                                color = Color(0xFFA7A7A7),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = state.filteredTasks,
                            key = { it.id }
                        ) { task ->
                            TaskItem(
                                task = task,
                                onToggleComplete = { viewModel.handleEvent(ChecklistContract.Event.OnToggleComplete(task)) },
                                onDelete = { viewModel.handleEvent(ChecklistContract.Event.OnDeleteTask(task)) },
                                onEdit = { viewModel.handleEvent(ChecklistContract.Event.OnEditTaskClick(task)) }
                            )
                        }
                        item { Spacer(Modifier.height(88.dp)) }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { viewModel.handleEvent(ChecklistContract.Event.OnAddTaskClick) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp),
            containerColor = TranslatorOrangeAccent,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add task")
        }
    }

    if (state.showAddEditSheet) {
        AddEditTaskBottomSheet(
            editingTask = state.editingTask,
            categories = state.categories,
            onSave = { title, desc, catId, dt, priority, reminder ->
                val event = ChecklistContract.Event.OnSaveTask(title, desc, catId, dt, priority, reminder)
                if (reminder && dt != null && dt > System.currentTimeMillis()) {
                    // có reminder → xin notif permission trước
                    pendingTaskParams = event
                    notificationPermission.request()
                } else {
                    viewModel.handleEvent(event)
                }
            },
            onDismiss = { viewModel.handleEvent(ChecklistContract.Event.OnDismissSheet) }
        )
    }

    if (state.showAddCategoryDialog) {
        AddCategoryDialog(
            onSave = { name, color ->
                viewModel.handleEvent(ChecklistContract.Event.OnSaveCategory(name, color))
            },
            onDismiss = { viewModel.handleEvent(ChecklistContract.Event.OnDismissCategoryDialog) }
        )
    }
}

// ---------------------------------------------------------------------------
// Preview-only stateless composable
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChecklistPreviewContent(
    state: ChecklistContract.State,
    onEvent: (ChecklistContract.Event) -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(homeBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // AppBar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TranslatorPrimary)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onEvent(ChecklistContract.Event.OnBackClick) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        text = "My Tasks",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onEvent(ChecklistContract.Event.OnAddCategoryClick) }) {
                        Text("+ List", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                }
            }

            // Progress bar
            if (state.totalCount > 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TranslatorPrimary)
                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${state.completedCount}/${state.totalCount} completed",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                        Text(
                            "${(state.progress * 100).toInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = TranslatorOrangeAccent,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }

            // Category chips
            if (state.categories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedCategoryId == null,
                            onClick = { onEvent(ChecklistContract.Event.OnCategorySelected(null)) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TranslatorPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(state.categories) { category ->
                        val catColor = try {
                            Color(android.graphics.Color.parseColor(category.colorHex))
                        } catch (e: Exception) { TranslatorPrimary }
                        FilterChip(
                            selected = state.selectedCategoryId == category.id,
                            onClick = { onEvent(ChecklistContract.Event.OnCategorySelected(category.id)) },
                            label = { Text(category.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = catColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Filter tabs
            TabRow(
                selectedTabIndex = state.filterTab.ordinal,
                containerColor = Color.White,
                contentColor = TranslatorPrimary,
                indicator = { tabPositions ->
                    if (state.filterTab.ordinal < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[state.filterTab.ordinal]),
                            color = TranslatorOrangeAccent,
                            height = 3.dp
                        )
                    }
                }
            ) {
                ChecklistContract.FilterTab.entries.forEach { tab ->
                    val count = when (tab) {
                        ChecklistContract.FilterTab.ALL -> state.tasks.size
                        ChecklistContract.FilterTab.ACTIVE -> state.tasks.count { !it.isCompleted }
                        ChecklistContract.FilterTab.COMPLETED -> state.tasks.count { it.isCompleted }
                    }
                    Tab(
                        selected = state.filterTab == tab,
                        onClick = { onEvent(ChecklistContract.Event.OnFilterTabSelected(tab)) },
                        text = {
                            Text(
                                text = "${tab.name.lowercase().replaceFirstChar { it.uppercase() }} ($count)",
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Content area
            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = TranslatorPrimary)
                    }
                }
                state.filteredTasks.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📋", fontSize = 64.sp)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = when (state.filterTab) {
                                    ChecklistContract.FilterTab.ALL -> "No tasks yet"
                                    ChecklistContract.FilterTab.ACTIVE -> "No active tasks"
                                    ChecklistContract.FilterTab.COMPLETED -> "No completed tasks"
                                },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0A0A0A)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Tap + to add your first task",
                                fontSize = 14.sp,
                                color = Color(0xFFA7A7A7),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = state.filteredTasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                onToggleComplete = { onEvent(ChecklistContract.Event.OnToggleComplete(task)) },
                                onDelete = { onEvent(ChecklistContract.Event.OnDeleteTask(task)) },
                                onEdit = { onEvent(ChecklistContract.Event.OnEditTaskClick(task)) }
                            )
                        }
                        item { Spacer(Modifier.height(88.dp)) }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { onEvent(ChecklistContract.Event.OnAddTaskClick) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp),
            containerColor = TranslatorOrangeAccent,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add task")
        }
    }
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

private val previewCategories = listOf(
    com.example.translatorappproject.domain.model.ChecklistCategory(id = 1L, name = "Work", colorHex = "#003366"),
    com.example.translatorappproject.domain.model.ChecklistCategory(id = 2L, name = "Personal", colorHex = "#FF6600")
)

private val previewTasks = listOf(
    com.example.translatorappproject.domain.model.ChecklistTask(
        id = 1L, title = "Buy groceries", description = "Milk, eggs, bread",
        categoryId = 2L, priority = com.example.translatorappproject.domain.model.TaskPriority.HIGH,
        isCompleted = false
    ),
    com.example.translatorappproject.domain.model.ChecklistTask(
        id = 2L, title = "Finish project report", description = "Q2 summary",
        categoryId = 1L, priority = com.example.translatorappproject.domain.model.TaskPriority.HIGH,
        isCompleted = false
    ),
    com.example.translatorappproject.domain.model.ChecklistTask(
        id = 3L, title = "Call dentist", description = "",
        categoryId = 2L, priority = com.example.translatorappproject.domain.model.TaskPriority.MEDIUM,
        isCompleted = true
    ),
    com.example.translatorappproject.domain.model.ChecklistTask(
        id = 4L, title = "Read book chapter 5", description = "Atomic Habits",
        categoryId = 2L, priority = com.example.translatorappproject.domain.model.TaskPriority.LOW,
        isCompleted = true
    )
)

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Checklist - Empty")
@Composable
private fun ChecklistEmptyPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        ChecklistPreviewContent(
            state = ChecklistContract.State(
                tasks = emptyList(),
                categories = emptyList(),
                isLoading = false,
                filterTab = ChecklistContract.FilterTab.ALL
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Checklist - With Tasks")
@Composable
private fun ChecklistWithTasksPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        ChecklistPreviewContent(
            state = ChecklistContract.State(
                tasks = previewTasks,
                categories = previewCategories,
                selectedCategoryId = null,
                isLoading = false,
                filterTab = ChecklistContract.FilterTab.ALL
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Checklist - Active Only")
@Composable
private fun ChecklistActiveTabPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        ChecklistPreviewContent(
            state = ChecklistContract.State(
                tasks = previewTasks,
                categories = previewCategories,
                selectedCategoryId = null,
                isLoading = false,
                filterTab = ChecklistContract.FilterTab.ACTIVE
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Checklist - Loading")
@Composable
private fun ChecklistLoadingPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        ChecklistPreviewContent(
            state = ChecklistContract.State(
                isLoading = true
            )
        )
    }
}
