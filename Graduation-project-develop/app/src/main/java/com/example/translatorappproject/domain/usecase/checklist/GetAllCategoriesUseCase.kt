package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.repository.ChecklistRepository
import kotlinx.coroutines.flow.Flow

class GetAllCategoriesUseCase(private val repository: ChecklistRepository) {
    operator fun invoke(): Flow<List<ChecklistCategory>> = repository.getAllCategories()
}
