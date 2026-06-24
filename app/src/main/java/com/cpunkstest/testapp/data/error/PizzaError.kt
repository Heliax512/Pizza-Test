package com.cpunkstest.testapp.data.error

sealed class PizzaError {
    data object Network : PizzaError()
    data object Empty : PizzaError()
    data class Http(val code: Int) : PizzaError()
    data object Unknown : PizzaError()
}
