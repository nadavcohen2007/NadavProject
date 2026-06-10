package com.example.yod_bet_finalpoject.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // UPDATED: Set to TRUE to use local Mock Data (No Server Required)
    // Set to FALSE to use Real Server (192.168.1.178)
    private const val USE_MOCK_DATA = true 

    private const val BASE_URL = "http://192.168.1.178:5000/api/"

    val instance: ApiService by lazy {
        if (USE_MOCK_DATA) {
            MockApiService()
        } else {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            retrofit.create(ApiService::class.java)
        }
    }
}
