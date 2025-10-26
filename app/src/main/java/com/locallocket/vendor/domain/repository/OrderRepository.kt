package com.locallocket.vendor.domain.repository

import com.locallocket.vendor.data.model.Order
import com.locallocket.vendor.util.Resource

interface OrderRepository {
    suspend fun getOrders(status: String? = null, page: Int = 0, size: Int = 20): Resource<List<Order>>
    suspend fun getOrderById(orderId: Long): Resource<Order>
    suspend fun acceptOrder(orderId: Long, estimatedDeliveryMinutes: Int): Resource<Order>
    suspend fun rejectOrder(orderId: Long, reason: String): Resource<Order>

    // ✅ NEW: Dedicated methods for each status transition
    suspend fun startPreparation(orderId: Long): Resource<Order>
    suspend fun markReady(orderId: Long): Resource<Order>
    suspend fun markOutForDelivery(orderId: Long): Resource<Order>
    suspend fun markDelivered(orderId: Long): Resource<Order>
}
