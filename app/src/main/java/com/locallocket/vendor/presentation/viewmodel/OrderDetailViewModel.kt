package com.locallocket.vendor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.vendor.data.model.Order
import com.locallocket.vendor.domain.repository.OrderRepository
import com.locallocket.vendor.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrderDetailState(
    val isLoading: Boolean = false,
    val order: Order? = null,
    val isUpdatingStatus: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrderDetailState())
    val state: StateFlow<OrderDetailState> = _state.asStateFlow()

    private var pollingJob: Job? = null

    fun loadOrderDetail(orderId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = orderRepository.getOrderById(orderId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isLoading = false
                    )
                    if (shouldPollOrder(result.data)) {
                        startOrderPolling(orderId)
                    }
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

    fun acceptOrder(orderId: Long, estimatedDeliveryMinutes: Int = 30) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            when (val result = orderRepository.acceptOrder(orderId, estimatedDeliveryMinutes)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isUpdatingStatus = false,
                        successMessage = "Order accepted successfully"
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isUpdatingStatus = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun rejectOrder(orderId: Long, reason: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            when (val result = orderRepository.rejectOrder(orderId, reason)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isUpdatingStatus = false,
                        successMessage = "Order rejected"
                    )
                    stopOrderPolling()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isUpdatingStatus = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    // ✅ NEW: Dedicated methods for each status transition
    fun startPreparation(orderId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            when (val result = orderRepository.startPreparation(orderId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isUpdatingStatus = false,
                        successMessage = "Order is now in preparation"
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isUpdatingStatus = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun markReady(orderId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            when (val result = orderRepository.markReady(orderId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isUpdatingStatus = false,
                        successMessage = "Order marked as ready"
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isUpdatingStatus = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun markOutForDelivery(orderId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            when (val result = orderRepository.markOutForDelivery(orderId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isUpdatingStatus = false,
                        successMessage = "Order is out for delivery"
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isUpdatingStatus = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun markDelivered(orderId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            when (val result = orderRepository.markDelivered(orderId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
                        isUpdatingStatus = false,
                        successMessage = "Order marked as delivered"
                    )
                    stopOrderPolling()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isUpdatingStatus = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun startOrderPolling(orderId: Long) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(15000)

                when (val result = orderRepository.getOrderById(orderId)) {
                    is Resource.Success -> {
                        _state.value = _state.value.copy(order = result.data)

                        if (!shouldPollOrder(result.data)) {
                            break
                        }
                    }
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun stopOrderPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun shouldPollOrder(order: Order?): Boolean {
        return order?.status in listOf(
            "PENDING",
            "ACCEPTED",
            "INPROGRESS",
            "READY",
            "OUTFORDELIVERY"
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _state.value = _state.value.copy(successMessage = null)
    }

    override fun onCleared() {
        super.onCleared()
        stopOrderPolling()
    }
}
