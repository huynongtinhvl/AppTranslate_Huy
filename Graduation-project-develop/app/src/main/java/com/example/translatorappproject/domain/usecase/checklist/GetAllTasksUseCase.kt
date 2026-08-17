package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository
import kotlinx.coroutines.flow.Flow

class GetAllTasksUseCase(private val repository: ChecklistRepository) {
    operator fun invoke(): Flow<List<ChecklistTask>> = repository.getAllTasks()
}
