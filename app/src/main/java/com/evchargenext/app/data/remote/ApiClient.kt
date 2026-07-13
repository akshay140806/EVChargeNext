package com.evchargenext.app.data.remote

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/"
    private var token: String? = null
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences("evchargenext_prefs", Context.MODE_PRIVATE)
        token = prefs?.getString("jwt_token", null)
    }

    fun saveToken(newToken: String) {
        token = newToken
        prefs?.edit()?.putString("jwt_token", newToken)?.apply()
    }

    fun getToken(): String? = token

    fun saveUserId(id: String) {
        prefs?.edit()?.putString("user_id", id)?.apply()
    }

    fun getCurrentUserId(): String = prefs?.getString("user_id", "") ?: ""

    fun clearToken() {
        token = null
        prefs?.edit()?.remove("jwt_token")?.apply()
        prefs?.edit()?.remove("user_id")?.apply()
    }

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
        token?.let { request.addHeader("Authorization", "Bearer $it") }
        chain.proceed(request.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
