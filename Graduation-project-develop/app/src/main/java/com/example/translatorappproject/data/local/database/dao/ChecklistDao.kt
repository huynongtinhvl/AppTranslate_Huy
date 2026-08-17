package com.example.translatorappproject.data.local.database.dao

import androidx.room.*
import com.example.translatorappproject.data.local.database.entity.ChecklistCategoryEntity
import com.example.translatorappproject.data.local.database.entity.ChecklistTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistDao {

    @Query("SELECT * FROM checklist_tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<ChecklistTaskEntity>>

    @Query("SELECT * FROM checklist_tasks WHERE categoryId = :categoryId ORDER BY createdAt DESC")
    fun getTasksByCategory(categoryId: Long): Flow<List<ChecklistTaskEntity>>

    @Query("SELECT * FROM checklist_tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): ChecklistTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: ChecklistTaskEntity): Long

    @Update
    suspend fun updateTask(task: ChecklistTaskEntity)

    @Delete
    suspend fun deleteTask(task: ChecklistTaskEntity)

    @Query("UPDATE checklist_tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun toggleComplete(id: Long, isCompleted: Boolean)

    @Query("SELECT * FROM checklist_tasks WHERE hasReminder = 1 AND isCompleted = 0")
    suspend fun getTasksWithReminder(): List<ChecklistTaskEntity>

    @Query("SELECT * FROM checklist_categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<ChecklistCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: ChecklistCategoryEntity): Long

    @Delete
    suspend fun deleteCategory(category: ChecklistCategoryEntity)
}
