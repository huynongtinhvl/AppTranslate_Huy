package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository

class GetTaskByIdUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(id: Long): ChecklistTask? = repository.getTaskById(id)
}
