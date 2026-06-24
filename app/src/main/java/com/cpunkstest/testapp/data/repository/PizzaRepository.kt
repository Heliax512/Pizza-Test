package com.cpunkstest.testapp.data.repository

import com.cpunkstest.testapp.data.error.ErrorMapper
import com.cpunkstest.testapp.data.error.PizzaError
import com.cpunkstest.testapp.data.error.PizzaException
import com.cpunkstest.testapp.data.model.Pizza
import com.cpunkstest.testapp.data.network.RetrofitClient

class PizzaRepository {

    suspend fun getPizzas(): List<Pizza> {
        return try {
            val pizzas = RetrofitClient.pizzaApi.getPizzas().pizzas
            if (pizzas.isEmpty()) {
                throw PizzaException(PizzaError.Empty)
            }
            pizzas
        } catch (e: PizzaException) {
            throw e
        } catch (e: Exception) {
            throw PizzaException(ErrorMapper.fromThrowable(e))
        }
    }
}
