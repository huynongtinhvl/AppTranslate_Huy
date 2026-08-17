package com.example.translatorappproject.presentation.feature.checklist

import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.model.TaskPriority
import com.example.translatorappproject.presentation.base.UiEffect
import com.example.translatorappproject.presentation.base.UiEvent
import com.example.translatorappproject.presentation.base.UiState

object ChecklistContract {

    enum class FilterTab { ALL, ACTIVE, COMPLETED }

    data class State(
        val tasks: List<ChecklistTask> = emptyList(),
        val categories: List<ChecklistCategory> = emptyList(),
        val selectedCategoryId: Long? = null,
        val filterTab: FilterTab = FilterTab.ALL,
        val isLoading: Boolean = true,
        val showAddEditSheet: Boolean = false,
        val editingTask: ChecklistTask? = null,
        val showAddCategoryDialog: Boolean = false
    ) : UiState {

        val filteredTasks: List<ChecklistTask>
            get() {
                val byCategory = if (selectedCategoryId != null)
                    tasks.filter { it.categoryId == selectedCategoryId }
                else tasks
                return when (filterTab) {
                    FilterTab.ALL -> byCategory
                    FilterTab.ACTIVE -> byCategory.filter { !it.isCompleted }
                    FilterTab.COMPLETED -> byCategory.filter { it.isCompleted }
                }
            }

        val completedCount: Int get() = tasks.count { it.isCompleted }
        val totalCount: Int get() = tasks.size
        val progress: Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    }

    sealed interface Event : UiEvent {
        data object OnBackClick : Event
        data class OnFilterTabSelected(val tab: FilterTab) : Event
        data class OnCategorySelected(val categoryId: Long?) : Event
        data object OnAddTaskClick : Event
        data class OnEditTaskClick(val task: ChecklistTask) : Event
        data class OnDeleteTask(val task: ChecklistTask) : Event
        data class OnToggleComplete(val task: ChecklistTask) : Event
        data class OnSaveTask(
            val title: String,
            val description: String,
            val categoryId: Long?,
            val dueDateTime: Long?,
            val priority: TaskPriority,
            val hasReminder: Boolean
        ) : Event
        data object OnDismissSheet : Event
        data object OnAddCategoryClick : Event
        data class OnSaveCategory(val name: String, val colorHex: String) : Event
        data class OnDeleteCategory(val category: ChecklistCategory) : Event
        data object OnDismissCategoryDialog : Event
    }

    sealed interface Effect : UiEffect {
        data object NavigateBack : Effect
        data class ShowError(val message: String) : Effect
        /** Fired when SCHEDULE_EXACT_ALARM permission is not granted — UI should open Settings */
        data object OpenAlarmSettings : Effect
    }
}
