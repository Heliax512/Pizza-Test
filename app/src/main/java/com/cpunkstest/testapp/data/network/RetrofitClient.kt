package com.cpunkstest.testapp.data.network

import com.cpunkstest.testapp.data.api.PizzaApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://oursongapp.com/"

    val pizzaApi: PizzaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PizzaApiService::class.java)
    }
}
