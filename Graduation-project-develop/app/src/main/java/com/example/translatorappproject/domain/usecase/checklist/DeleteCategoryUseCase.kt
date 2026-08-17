package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.model.ChecklistCategory
import com.example.translatorappproject.domain.repository.ChecklistRepository

class DeleteCategoryUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(category: ChecklistCategory) =
        repository.deleteCategory(category)
}
