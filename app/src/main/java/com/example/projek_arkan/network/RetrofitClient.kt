package com.example.projek_arkan.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://hjbcqbxcravmknmvaxqh.supabase.co/rest/v1/"
    private const val PUBLISHABLE_KEY = "sb_publishable_WybBE4PxMq3qPyAw5NAGBA_5fozknCo"

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()
            .header("apikey", PUBLISHABLE_KEY)
            .header("Authorization", "Bearer $PUBLISHABLE_KEY")
            .header("Accept", "application/json")

        // Set Content-Type hanya untuk request yang memiliki body (POST/PATCH)
        if (original.body != null && original.header("Content-Type") == null) {
            builder.header("Content-Type", "application/json")
        }

        chain.proceed(builder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val apiService: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}