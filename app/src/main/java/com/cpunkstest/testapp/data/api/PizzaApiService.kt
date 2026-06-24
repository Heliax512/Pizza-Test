package com.cpunkstest.testapp.data.api

import com.cpunkstest.testapp.data.model.PizzasResponse
import retrofit2.http.GET

interface PizzaApiService {
    @GET("api/pizzas")
    suspend fun getPizzas(): PizzasResponse
}
