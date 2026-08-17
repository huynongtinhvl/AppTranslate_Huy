package com.example.translatorappproject.presentation.feature.checklist

import android.app.AlarmManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.usecase.checklist.*
import com.example.translatorappproject.presentation.base.MviViewModel
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ChecklistViewModel(
    private val context: Context,
    private val getAllTasksUseCase: GetAllTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val toggleTaskCompleteUseCase: ToggleTaskCompleteUseCase,
    private val getAllCategoriesUseCase: GetAllCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : MviViewModel<ChecklistContract.State, ChecklistContract.Event, ChecklistContract.Effect>(
    ChecklistContract.State()
) {

    init {
        ChecklistNotificationManager.createNotificationChannel(context)
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                getAllTasksUseCase(),
                getAllCategoriesUseCase()
            ) { tasks, categories -> tasks to categories }
                .collect { (tasks, categories) ->
                    updateState { copy(tasks = tasks, categories = categories, isLoading = false) }
                }
        }
    }

    override fun handleEvent(event: ChecklistContract.Event) {
        when (event) {
            ChecklistContract.Event.OnBackClick ->
                sendEffect(ChecklistContract.Effect.NavigateBack)

            is ChecklistContract.Event.OnFilterTabSelected ->
                updateState { copy(filterTab = event.tab) }

            is ChecklistContract.Event.OnCategorySelected ->
                updateState { copy(selectedCategoryId = event.categoryId) }

            ChecklistContract.Event.OnAddTaskClick ->
                updateState { copy(showAddEditSheet = true, editingTask = null) }

            is ChecklistContract.Event.OnEditTaskClick ->
                updateState { copy(showAddEditSheet = true, editingTask = event.task) }

            is ChecklistContract.Event.OnDeleteTask -> deleteTask(event.task)

            is ChecklistContract.Event.OnToggleComplete -> toggleComplete(event.task)

            is ChecklistContract.Event.OnSaveTask -> saveTask(event)

            ChecklistContract.Event.OnDismissSheet ->
                updateState { copy(showAddEditSheet = false, editingTask = null) }

            ChecklistContract.Event.OnAddCategoryClick ->
                updateState { copy(showAddCategoryDialog = true) }

            is ChecklistContract.Event.OnSaveCategory ->
                saveCategory(event.name, event.colorHex)

            is ChecklistContract.Event.OnDeleteCategory -> deleteCategory(event.category)

            ChecklistContract.Event.OnDismissCategoryDialog ->
                updateState { copy(showAddCategoryDialog = false) }
        }
    }

    private fun saveTask(event: ChecklistContract.Event.OnSaveTask) {
        Log.d("trunghd", "saveTask() | title=${event.title} | hasReminder=${event.hasReminder} | dueDateTime=${event.dueDateTime} | now=${System.currentTimeMillis()}")
        viewModelScope.launch {
            val editing = currentState.editingTask
            val task = editing?.copy(
                title = event.title,
                description = event.description,
                categoryId = event.categoryId,
                dueDateTime = event.dueDateTime,
                priority = event.priority,
                hasReminder = event.hasReminder
            ) ?: ChecklistTask(
                title = event.title,
                description = event.description,
                categoryId = event.categoryId,
                dueDateTime = event.dueDateTime,
                priority = event.priority,
                hasReminder = event.hasReminder
            )

            val savedId = if (editing != null) {
                updateTaskUseCase(task)
                editing.id
            } else {
                addTaskUseCase(task)
            }

            Log.d("trunghd", "task saved | savedId=$savedId | hasReminder=${event.hasReminder} | dueDateTime=${event.dueDateTime}")

            if (event.hasReminder && event.dueDateTime != null && event.dueDateTime > System.currentTimeMillis()) {
                Log.d("trunghd", "scheduling alarm via setAlarmClock | API=${Build.VERSION.SDK_INT}")
                // setAlarmClock k cần SCHEDULE_EXACT_ALARM, bypass Doze luôn
                ChecklistNotificationManager.scheduleAlarm(
                    context, savedId, event.title, event.dueDateTime
                )
            } else {
                Log.d("trunghd", "no reminder or dueDateTime already passed | hasReminder=${event.hasReminder} | dueDateTime=${event.dueDateTime}")
                ChecklistNotificationManager.cancelAlarm(context, savedId)
            }

            updateState { copy(showAddEditSheet = false, editingTask = null) }
        }
    }

    private fun deleteTask(task: ChecklistTask) {
        viewModelScope.launch {
            ChecklistNotificationManager.cancelAlarm(context, task.id)
            deleteTaskUseCase(task)
        }
    }

    private fun toggleComplete(task: ChecklistTask) {
        viewModelScope.launch {
            val newCompleted = !task.isCompleted
            toggleTaskCompleteUseCase(task.id, newCompleted)
            if (newCompleted) ChecklistNotificationManager.cancelAlarm(context, task.id)
        }
    }

    private fun saveCategory(name: String, colorHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            addCategoryUseCase(ChecklistCategory(name = name.trim(), colorHex = colorHex))
            updateState { copy(showAddCategoryDialog = false) }
        }
    }

    private fun deleteCategory(category: ChecklistCategory) {
        viewModelScope.launch {
            deleteCategoryUseCase(category)
            if (currentState.selectedCategoryId == category.id)
                updateState { copy(selectedCategoryId = null) }
        }
    }
}
