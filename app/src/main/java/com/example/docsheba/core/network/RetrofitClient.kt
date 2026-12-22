package com.example.docsheba.core.network

import android.content.Context
import com.example.docsheba.BuildConfig
import com.example.docsheba.core.session.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://doc-sheba-server.vercel.app/"

    @Volatile
    private var api: ApiService? = null

    fun getApi(context: Context): ApiService {
        return api ?: synchronized(this) {
            api ?: buildApi(context.applicationContext).also { api = it }
        }
    }

    private fun buildApi(appContext: Context): ApiService {
        val session = SessionManager(appContext)
        val logger = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.ENABLE_HTTP_LOGS) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .addInterceptor(logger)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}