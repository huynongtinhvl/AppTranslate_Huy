package com.example.translatorappproject.domain.usecase.checklist

import com.example.translatorappproject.domain.repository.ChecklistRepository

class ToggleTaskCompleteUseCase(private val repository: ChecklistRepository) {
    suspend operator fun invoke(id: Long, isCompleted: Boolean) =
        repository.toggleComplete(id, isCompleted)
}
