package com.example.espaciapp.data.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit para comunicación con ESP32
 */
object RetrofitClient {
    
    private var baseUrl = "http://192.168.43.189/"
    
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()
    
    private var retrofit: Retrofit = createRetrofit()
    
    val apiService: ApiService
        get() = retrofit.create(ApiService::class.java)
    
    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    fun updateBaseUrl(ip: String) {
        baseUrl = if (ip.startsWith("http://")) {
            if (ip.endsWith("/")) ip else "$ip/"
        } else {
            "http://$ip/"
        }
        retrofit = createRetrofit()
    }
    
    fun getBaseUrl(): String = baseUrl
}
