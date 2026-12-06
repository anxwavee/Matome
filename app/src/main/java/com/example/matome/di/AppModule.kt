package com.example.matome.di

import com.example.matome.data.repository.AnalyticsRepositoryImpl
import com.example.matome.data.repository.AuthRepositoryImpl
import com.example.matome.data.repository.CourseRepositoryImpl
import com.example.matome.data.repository.SettingsRepositoryImpl
import com.example.matome.data.repository.TaskRepositoryImpl
import com.example.matome.domain.repository.AnalyticsRepository
import com.example.matome.domain.repository.AuthRepository
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.SettingsRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.domain.usecase.DeleteCourseUseCase
import com.example.matome.domain.usecase.FilterTasksUseCase
import com.example.matome.domain.usecase.GetActivityUseCase
import com.example.matome.domain.usecase.SaveCourseUseCase
import com.example.matome.domain.usecase.SaveTaskUseCase
import com.example.matome.domain.usecase.ToggleTaskCompletedUseCase
import com.example.matome.presentation.MainViewModel
import com.example.matome.presentation.auth.LoginViewModel
import com.example.matome.presentation.course.CourseDetailViewModel
import com.example.matome.presentation.courseedit.CourseEditViewModel
import com.example.matome.presentation.home.HomeViewModel
import com.example.matome.presentation.settings.SettingsViewModel
import com.example.matome.presentation.taskdetail.TaskDetailViewModel
import com.example.matome.presentation.taskedit.TaskEditViewModel
import com.example.matome.presentation.tasks.TasksViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {
    single<AnalyticsRepository> { AnalyticsRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<TaskRepository> { TaskRepositoryImpl(get(), get()) }
    single<CourseRepository> { CourseRepositoryImpl(get(), get(), get(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(androidContext()) }
}

val useCaseModule = module {
    factory { FilterTasksUseCase() }
    factory { GetActivityUseCase() }
    factory { SaveTaskUseCase(get(), get()) }
    factory { ToggleTaskCompletedUseCase(get(), get()) }
    factory { SaveCourseUseCase(get()) }
    factory { DeleteCourseUseCase(get(), get()) }
}

val viewModelModule = module {
    viewModel { MainViewModel(get(), get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { TasksViewModel(get(), get(), get(), get()) }
    viewModel { params -> TaskDetailViewModel(params.get(), get(), get(), get()) }
    viewModel { params -> TaskEditViewModel(params.get(), get(), get(), get()) }
    viewModel { params -> CourseDetailViewModel(params.get(), get(), get(), get(), get()) }
    viewModel { params -> CourseEditViewModel(params.get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get()) }
}
