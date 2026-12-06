package com.example.matome

import android.app.Application
import com.example.matome.data.push.createNotificationChannel
import com.example.matome.di.databaseModule
import com.example.matome.di.firebaseModule
import com.example.matome.di.networkModule
import com.example.matome.di.repositoryModule
import com.example.matome.di.useCaseModule
import com.example.matome.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MatomeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel(this)
        startKoin {
            androidLogger()
            androidContext(this@MatomeApp)
            modules(networkModule, databaseModule, firebaseModule, repositoryModule, useCaseModule, viewModelModule)
        }
    }
}
