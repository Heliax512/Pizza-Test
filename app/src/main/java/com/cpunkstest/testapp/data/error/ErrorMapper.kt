package com.cpunkstest.testapp.data.error

import java.io.IOException
import retrofit2.HttpException

object ErrorMapper {

    fun fromThrowable(throwable: Throwable): PizzaError = when (throwable) {
        is PizzaException -> throwable.error
        is IOException -> PizzaError.Network
        is HttpException -> PizzaError.Http(throwable.code())
        else -> PizzaError.Unknown
    }
}

class PizzaException(val error: PizzaError) : Exception()
