package com.example.memestreamapp.di

import android.content.Context
import com.example.memestreamapp.data.local.MemeDatabase
import com.example.memestreamapp.data.remote.MemeApiService
import com.example.memestreamapp.data.repository.MemeRepository
import com.example.memestreamapp.util.NetworkConnectivityObserver
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AppModule {

    private const val BASE_URL = "http://10.0.2.2:3000/" // Use 10.0.2.2 for Android emulator to access host localhost

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val memeApiService: MemeApiService by lazy {
        retrofit.create(MemeApiService::class.java)
    }

    fun provideMemeDatabase(context: Context): MemeDatabase {
        return MemeDatabase.getDatabase(context)
    }

    fun provideMemeDao(database: MemeDatabase) = database.memeDao()

    fun provideConnectivityObserver(context: Context): NetworkConnectivityObserver {
        return NetworkConnectivityObserver(context)
    }

    fun provideMemeRepository(
        memeDao: com.example.memestreamapp.data.local.dao.MemeDao,
        memeApiService: MemeApiService,
        connectivityObserver: NetworkConnectivityObserver
    ): MemeRepository {
        return MemeRepository(memeDao, memeApiService, connectivityObserver)
    }
}