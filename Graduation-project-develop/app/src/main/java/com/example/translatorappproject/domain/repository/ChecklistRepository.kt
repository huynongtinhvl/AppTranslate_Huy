package com.example.translatorappproject.domain.repository

import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.model.ChecklistTask
import kotlinx.coroutines.flow.Flow

interface ChecklistRepository {
    fun getAllTasks(): Flow<List<ChecklistTask>>
    fun getTasksByCategory(categoryId: Long): Flow<List<ChecklistTask>>
    suspend fun getTaskById(id: Long): ChecklistTask?
    suspend fun insertTask(task: ChecklistTask): Long
    suspend fun updateTask(task: ChecklistTask)
    suspend fun deleteTask(task: ChecklistTask)
    suspend fun toggleComplete(id: Long, isCompleted: Boolean)

    fun getAllCategories(): Flow<List<ChecklistCategory>>
    suspend fun insertCategory(category: ChecklistCategory): Long
    suspend fun deleteCategory(category: ChecklistCategory)
}
