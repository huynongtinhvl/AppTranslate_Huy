package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistTask
import com.example.translatorappproject.domain.repository.ChecklistRepository
import kotlinx.coroutines.flow.Flow

class GetTasksByCategoryUseCase(private val repository: ChecklistRepository) {
    operator fun invoke(categoryId: Long): Flow<List<ChecklistTask>> =
        repository.getTasksByCategory(categoryId)
}
