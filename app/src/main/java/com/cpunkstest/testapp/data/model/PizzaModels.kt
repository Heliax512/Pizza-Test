package com.cpunkstest.testapp.data.model

import com.google.gson.annotations.SerializedName

data class PizzasResponse(
    @SerializedName("pizzas") val pizzas: List<Pizza>,
)

data class Pizza(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("variants") val variants: List<PizzaVariant>,
    @SerializedName("default_size") val defaultSize: String,
) {
    fun priceForSize(size: String): Double =
        variants.firstOrNull { it.size == size }?.price ?: variants.first().price
}

data class PizzaVariant(
    @SerializedName("size") val size: String,
    @SerializedName("price") val price: Double,
)
