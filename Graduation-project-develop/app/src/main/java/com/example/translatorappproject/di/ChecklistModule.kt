package com.example.translatorappproject.di

import com.example.translatorappproject.data.repository.ChecklistRepositoryImpl
import com.example.translatorappproject.domain.repository.ChecklistRepository
import com.example.translatorappproject.domain.usecase.checklist.*
import com.example.translatorappproject.presentation.feature.checklist.ChecklistViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val checklistModule = module {
    single<ChecklistRepository> { ChecklistRepositoryImpl(get()) }

    factory { GetAllTasksUseCase(get()) }
    factory { GetTasksByCategoryUseCase(get()) }
    factory { GetTaskByIdUseCase(get()) }
    factory { AddTaskUseCase(get()) }
    factory { UpdateTaskUseCase(get()) }
    factory { DeleteTaskUseCase(get()) }
    factory { ToggleTaskCompleteUseCase(get()) }
    factory { GetAllCategoriesUseCase(get()) }
    factory { AddCategoryUseCase(get()) }
    factory { DeleteCategoryUseCase(get()) }

    viewModel {
        ChecklistViewModel(
            context = androidContext(),
            getAllTasksUseCase = get(),
            addTaskUseCase = get(),
            updateTaskUseCase = get(),
            deleteTaskUseCase = get(),
            toggleTaskCompleteUseCase = get(),
            getAllCategoriesUseCase = get(),
            addCategoryUseCase = get(),
            deleteCategoryUseCase = get()
        )
    }
}
