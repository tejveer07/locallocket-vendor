package com.locallocket.vendor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.vendor.data.model.CreateProductRequest
import com.locallocket.vendor.data.model.Product
import com.locallocket.vendor.data.model.UpdateProductRequest
import com.locallocket.vendor.domain.repository.ProductRepository
import com.locallocket.vendor.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductsState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductsState())
    val state: StateFlow<ProductsState> = _state.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = productRepository.getProducts()) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        products = result.data ?: emptyList(),
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
            }
        }
    }

    fun createProduct(request: CreateProductRequest) {
        viewModelScope.launch {
            when (val result = productRepository.createProduct(request)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        successMessage = "Product created successfully"
                    )
                    loadProducts()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun updateProduct(productId: Long, request: UpdateProductRequest) {
        viewModelScope.launch {
            when (val result = productRepository.updateProduct(productId, request)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        successMessage = "Product updated successfully"
                    )
                    loadProducts()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun updateStock(productId: Long, stock: Int) {
        viewModelScope.launch {
            when (val result = productRepository.updateStock(productId, stock)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        successMessage = "Stock updated successfully"
                    )
                    loadProducts()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            when (val result = productRepository.deleteProduct(productId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        successMessage = "Product deleted successfully"
                    )
                    loadProducts()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _state.value = _state.value.copy(successMessage = null)
    }
}
