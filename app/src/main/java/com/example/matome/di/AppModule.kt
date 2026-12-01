package com.example.matome.di

import com.example.matome.data.repository.AnalyticsRepositoryImpl
import com.example.matome.data.repository.AuthRepositoryImpl
import com.example.matome.data.repository.TaskRepositoryImpl
import com.example.matome.domain.repository.AnalyticsRepository
import com.example.matome.domain.repository.AuthRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.presentation.auth.LoginViewModel
import com.example.matome.presentation.tasks.TasksViewModel
import com.example.matome.ui.profile.ProfileViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single<AnalyticsRepository> { AnalyticsRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<TaskRepository> { TaskRepositoryImpl(get(), get(), get()) }

    viewModel { TasksViewModel(get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { ProfileViewModel(get()) }
}
