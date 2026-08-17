package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository

class DeleteTaskUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(task: ChecklistTask) = repository.deleteTask(task)
}
