package com.locallocket.vendor.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.vendor.data.model.Order
import com.locallocket.vendor.data.model.OrderStatistics
import com.locallocket.vendor.domain.repository.OrderRepository
import com.locallocket.vendor.util.Constants
import com.locallocket.vendor.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class DashboardState(
    val isLoading: Boolean = false,
    val statistics: OrderStatistics? = null,
    val pendingOrders: List<Order> = emptyList(),
    val error: String? = null
)

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private var pollingJob: Job? = null

    init {
        loadDashboardData()
        startPolling()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadDashboardData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            // Load ALL orders (no status filter) to calculate statistics
            when (val ordersResult = orderRepository.getOrders(status = null, page = 0, size = 1000)) {
                is Resource.Success -> {
                    val allOrders = ordersResult.data ?: emptyList()

                    // Calculate statistics from orders
                    val statistics = calculateStatistics(allOrders)

                    // Filter pending orders for display
                    val pendingOrders = allOrders.filter {
                        it.status == Constants.ORDER_STATUS_PENDING
                    }.take(10)

                    _state.value = _state.value.copy(
                        statistics = statistics,
                        pendingOrders = pendingOrders,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = ordersResult.message,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun calculateStatistics(orders: List<Order>): OrderStatistics {
        val totalOrders = orders.size

        val pendingOrders = orders.count { it.status == Constants.ORDER_STATUS_PENDING }
        val confirmedOrders = orders.count {
            it.status == Constants.ORDER_STATUS_CONFIRMED ||
                    it.status == Constants.ORDER_STATUS_PREPARING
        }
        val completedOrders = orders.count { it.status == Constants.ORDER_STATUS_DELIVERED }

        // Calculate total revenue from delivered orders
        val totalRevenue = orders
            .filter { it.status == Constants.ORDER_STATUS_DELIVERED }
            .fold(BigDecimal.ZERO) { acc, order -> acc.add(order.totalAmount) }

        // Calculate today's statistics
        val today = LocalDate.now()
        val todayOrders = orders.filter { order ->
            try {
                val orderDate = parseOrderDate(order.createdAt)
                orderDate == today
            } catch (e: Exception) {
                false
            }
        }

        val todayOrderCount = todayOrders.size
        val todayRevenue = todayOrders
            .filter { it.status == Constants.ORDER_STATUS_DELIVERED }
            .fold(BigDecimal.ZERO) { acc, order -> acc.add(order.totalAmount) }

        return OrderStatistics(
            totalOrders = totalOrders,
            pendingOrders = pendingOrders,
            confirmedOrders = confirmedOrders,
            completedOrders = completedOrders,
            totalRevenue = totalRevenue,
            todayOrders = todayOrderCount,
            todayRevenue = todayRevenue
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun parseOrderDate(dateString: String): LocalDate {
        // Parse: "2025-10-16T14:44:02.685063"
        return try {
            val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
            LocalDate.parse(dateString.split("T")[0])
        } catch (e: Exception) {
            LocalDate.now()
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(30000) // Poll every 30 seconds
                loadDashboardData()
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}





//package com.locallocket.vendor.presentation.viewmodel
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.locallocket.vendor.data.model.Order
//import com.locallocket.vendor.data.model.OrderStatistics
//import com.locallocket.vendor.domain.repository.OrderRepository
//import com.locallocket.vendor.util.Constants
//import com.locallocket.vendor.util.Resource
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.Job
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
//data class DashboardState(
//    val isLoading: Boolean = false,
//    val statistics: OrderStatistics? = null,
//    val pendingOrders: List<Order> = emptyList(),
//    val error: String? = null
//)
//
//@HiltViewModel
//class DashboardViewModel @Inject constructor(
//    private val orderRepository: OrderRepository
//) : ViewModel() {
//
//    private val _state = MutableStateFlow(DashboardState())
//    val state: StateFlow<DashboardState> = _state.asStateFlow()
//
//    private var pollingJob: Job? = null
//
//    init {
//        loadDashboardData()
//        startPolling()
//    }
//
//    fun loadDashboardData() {
//        viewModelScope.launch {
//            _state.value = _state.value.copy(isLoading = true, error = null)
//
//            // Load statistics
//            when (val statsResult = orderRepository.getOrderStatistics()) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(
//                        statistics = statsResult.data,
//                        isLoading = false
//                    )
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(
//                        error = statsResult.message,
//                        isLoading = false
//                    )
//                }
//                is Resource.Loading -> {
//                    _state.value = _state.value.copy(isLoading = true)
//                }
//            }
//
//            // Load pending orders
//            when (val ordersResult = orderRepository.getOrders(
//                status = Constants.ORDER_STATUS_PENDING,
//                page = 0,
//                size = 10
//            )) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(
//                        pendingOrders = ordersResult.data ?: emptyList()
//                    )
//                }
//                is Resource.Error -> {
//                    // Don't override error if stats already failed
//                    if (_state.value.error == null) {
//                        _state.value = _state.value.copy(error = ordersResult.message)
//                    }
//                }
//                is Resource.Loading -> {}
//            }
//        }
//    }
//
//    private fun startPolling() {
//        pollingJob?.cancel()
//        pollingJob = viewModelScope.launch {
//            while (true) {
//                delay(30000) // Poll every 30 seconds
//                loadDashboardData()
//            }
//        }
//    }
//
//    fun clearError() {
//        _state.value = _state.value.copy(error = null)
//    }
//
//    override fun onCleared() {
//        super.onCleared()
//        pollingJob?.cancel()
//    }
//}
