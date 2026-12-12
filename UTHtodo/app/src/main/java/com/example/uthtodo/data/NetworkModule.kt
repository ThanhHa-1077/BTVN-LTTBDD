package com.example.uthtodo.data

import com.example.uthtodo.model.SmartTasksApi
import com.example.uthtodo.model.SmartTasksRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    private const val BASE_URL = "https://your-mock-api-url.com/" // Nhớ có dấu '/' ở cuối

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val smartTasksApi: SmartTasksApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SmartTasksApi::class.java)
    }

    val repository: SmartTasksRepository by lazy {
        SmartTasksRepository(api = smartTasksApi)
    }
}