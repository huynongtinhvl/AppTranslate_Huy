package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository

class UpdateTaskUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(task: ChecklistTask) = repository.updateTask(task)
}
