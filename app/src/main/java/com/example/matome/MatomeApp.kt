package com.example.matome

import android.app.Application
import com.example.matome.di.appModule
import com.example.matome.di.firebaseModule
import com.example.matome.di.networkModule
import com.example.matome.notifications.createNotificationChannel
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
            modules(networkModule, firebaseModule, appModule)
        }
    }
}