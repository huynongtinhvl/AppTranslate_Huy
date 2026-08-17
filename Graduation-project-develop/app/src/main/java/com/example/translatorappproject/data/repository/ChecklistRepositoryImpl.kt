package com.example.translatorappproject.data.repository

import com.example.translatorappproject.data.local.database.dao.ChecklistDao
import com.example.translatorappproject.data.mapper.toDomain
import com.example.translatorappproject.data.mapper.toEntity
import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChecklistRepositoryImpl(
    private val dao: ChecklistDao
) : ChecklistRepository {

    override fun getAllTasks(): Flow<List<ChecklistTask>> =
        dao.getAllTasks().map { it.map { entity -> entity.toDomain() } }

    override fun getTasksByCategory(categoryId: Long): Flow<List<ChecklistTask>> =
        dao.getTasksByCategory(categoryId).map { it.map { entity -> entity.toDomain() } }

    override suspend fun getTaskById(id: Long): ChecklistTask? =
        dao.getTaskById(id)?.toDomain()

    override suspend fun insertTask(task: ChecklistTask): Long =
        dao.insertTask(task.toEntity())

    override suspend fun updateTask(task: ChecklistTask) =
        dao.updateTask(task.toEntity())

    override suspend fun deleteTask(task: ChecklistTask) =
        dao.deleteTask(task.toEntity())

    override suspend fun toggleComplete(id: Long, isCompleted: Boolean) =
        dao.toggleComplete(id, isCompleted)

    override fun getAllCategories(): Flow<List<ChecklistCategory>> =
        dao.getAllCategories().map { it.map { entity -> entity.toDomain() } }

    override suspend fun insertCategory(category: ChecklistCategory): Long =
        dao.insertCategory(category.toEntity())

    override suspend fun deleteCategory(category: ChecklistCategory) =
        dao.deleteCategory(category.toEntity())
}
