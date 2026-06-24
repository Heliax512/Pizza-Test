package com.cpunkstest.testapp.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cpunkstest.testapp.data.error.ErrorMapper
import com.cpunkstest.testapp.data.error.PizzaError
import com.cpunkstest.testapp.data.error.PizzaException
import com.cpunkstest.testapp.data.image.PizzaImagePreloader
import com.cpunkstest.testapp.data.model.Pizza
import com.cpunkstest.testapp.data.repository.PizzaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PizzaUiState(
    val isLoading: Boolean = true,
    val imagesReady: Boolean = false,
    val pizzas: List<Pizza> = emptyList(),
    val selectedPizzaIndex: Int = 0,
    val selectedSize: String = "M",
    val quantity: Int = 1,
    val error: PizzaError? = null,
) {
    val selectedPizza: Pizza?
        get() = pizzas.getOrNull(selectedPizzaIndex)

    val totalPrice: Double
        get() = (selectedPizza?.priceForSize(selectedSize) ?: 0.0) * quantity

    val isReadyForMain: Boolean
        get() = !isLoading && pizzas.isNotEmpty() && imagesReady && error == null
}

class PizzaViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val repository = PizzaRepository()
    private val imagePreloader = PizzaImagePreloader(application)

    private val _uiState = MutableStateFlow(PizzaUiState())
    val uiState: StateFlow<PizzaUiState> = _uiState.asStateFlow()

    init {
        loadPizzas()
    }

    fun retry() {
        loadPizzas()
    }

    private fun loadPizzas() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, imagesReady = false, error = null)
            }
            try {
                val pizzas = repository.getPizzas()
                val defaultSize = pizzas.firstOrNull()?.defaultSize ?: "M"
                imagePreloader.preloadAll(pizzas.map { it.imageUrl })
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        imagesReady = true,
                        pizzas = pizzas,
                        selectedSize = defaultSize,
                        error = null,
                    )
                }
            } catch (e: PizzaException) {
                _uiState.update {
                    it.copy(isLoading = false, imagesReady = false, error = e.error)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        imagesReady = false,
                        error = ErrorMapper.fromThrowable(e),
                    )
                }
            }
        }
    }

    fun onPizzaSelected(index: Int) {
        val pizza = _uiState.value.pizzas.getOrNull(index) ?: return
        _uiState.update {
            it.copy(
                selectedPizzaIndex = index,
                selectedSize = pizza.defaultSize,
                quantity = 1,
            )
        }
    }

    fun onSizeSelected(size: String) {
        _uiState.update { it.copy(selectedSize = size) }
    }

    fun onQuantityIncrease() {
        _uiState.update { it.copy(quantity = it.quantity + 1) }
    }

    fun onQuantityDecrease() {
        _uiState.update {
            val newQuantity = (it.quantity - 1).coerceAtLeast(1)
            it.copy(quantity = newQuantity)
        }
    }
}
