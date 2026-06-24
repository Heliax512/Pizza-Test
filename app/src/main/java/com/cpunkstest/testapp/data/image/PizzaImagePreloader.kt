package com.cpunkstest.testapp.data.image

import android.content.Context
import coil.imageLoader
import coil.request.ErrorResult
import coil.request.ImageRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class PizzaImagePreloader(private val context: Context) {

    suspend fun preloadAll(urls: List<String>) {
        val loader = context.imageLoader
        coroutineScope {
            urls.map { url ->
                async {
                    val result = loader.execute(
                        ImageRequest.Builder(context)
                            .data(url)
                            .build(),
                    )
                    if (result is ErrorResult) {
                        throw result.throwable
                    }
                }
            }.awaitAll()
        }
    }
}
