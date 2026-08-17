package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.repository.ChecklistRepository

class AddCategoryUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(category: ChecklistCategory): Long =
        repository.insertCategory(category)
}
