package com.tkofficial.faabox.di

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.data.local.database.FaaBoxDatabase
import com.tkofficial.faabox.data.local.preferences.UserPreferencesRepository
import com.tkofficial.faabox.data.remote.api.FaaBoxApiService
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(FaaBoxConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(FaaBoxConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(FaaBoxConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "FaaBox-Android/1.0")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(com.tkofficial.faabox.core.network.SafeGetRetryInterceptor())
            .build()
    }

    val apiService: FaaBoxApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FaaBoxConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FaaBoxApiService::class.java)
    }

    val database: FaaBoxDatabase by lazy {
        FaaBoxDatabase.create(appContext)
    }

    val preferences: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val downloadController: com.tkofficial.faabox.download.DownloadController by lazy {
        com.tkofficial.faabox.download.DownloadController(
            context = appContext,
            dao = database.downloadTaskDao()
        )
    }

    val repository: FaaBoxRepository by lazy {
        FaaBoxRepository(
            context = appContext,
            api = apiService,
            db = database,
            moshi = moshi
        )
    }
}
