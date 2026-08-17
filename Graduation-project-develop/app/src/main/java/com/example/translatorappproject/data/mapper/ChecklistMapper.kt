package com.example.translatorappproject.data.mapper

import com.example.translatorappproject.data.local.database.entity.ChecklistCategoryEntity
import com.example.translatorappproject.data.local.database.entity.ChecklistTaskEntity
import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.model.TaskPriority

fun ChecklistTaskEntity.toDomain() = ChecklistTask(
    id = id,
    title = title,
    description = description,
    categoryId = categoryId,
    dueDateTime = dueDateTime,
    priority = runCatching { TaskPriority.valueOf(priority) }.getOrDefault(TaskPriority.MEDIUM),
    isCompleted = isCompleted,
    hasReminder = hasReminder,
    createdAt = createdAt
)

fun ChecklistTask.toEntity() = ChecklistTaskEntity(
    id = id,
    title = title,
    description = description,
    categoryId = categoryId,
    dueDateTime = dueDateTime,
    priority = priority.name,
    isCompleted = isCompleted,
    hasReminder = hasReminder,
    createdAt = createdAt
)

fun ChecklistCategoryEntity.toDomain() = ChecklistCategory(
    id = id,
    name = name,
    colorHex = colorHex
)

fun ChecklistCategory.toEntity() = ChecklistCategoryEntity(
    id = id,
    name = name,
    colorHex = colorHex
)
