package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository

class AddTaskUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(task: ChecklistTask): Long = repository.insertTask(task)
}
