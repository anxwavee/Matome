package com.example.matome.di

import com.example.matome.BuildConfig
import com.example.matome.data.remote.MatomeApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// the courses JSON is served straight from the GitHub repo (api/courses.json)
private const val BASE_URL = "https://raw.githubusercontent.com/anxwavee/Matome/main/api/"

val networkModule = module {

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single { get<Retrofit>().create(MatomeApi::class.java) }
}
