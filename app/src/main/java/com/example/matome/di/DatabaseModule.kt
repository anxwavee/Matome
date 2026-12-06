package com.example.matome.di

import androidx.room.Room
import com.example.matome.data.local.MatomeDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {

    single {
        Room.databaseBuilder(androidContext(), MatomeDatabase::class.java, "matome.db").build()
    }

    single { get<MatomeDatabase>().courseDao() }
}
