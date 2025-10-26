package com.locallocket.vendor.data.repository

import com.locallocket.vendor.data.api.VendorApi
import com.locallocket.vendor.data.model.AcceptOrderRequest
import com.locallocket.vendor.data.model.Order
import com.locallocket.vendor.data.model.RejectOrderRequest
import com.locallocket.vendor.domain.repository.OrderRepository
import com.locallocket.vendor.util.ErrorParser
import com.locallocket.vendor.util.Resource
import retrofit2.Response
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val api: VendorApi
) : OrderRepository {

    override suspend fun getOrders(status: String?, page: Int, size: Int): Resource<List<Order>> {
        return try {
            val response = api.getOrders(status, page, size)
            when {
                response.isSuccessful -> {
                    val pagedResponse = response.body()
                    if (pagedResponse != null) {
                        Resource.Success(pagedResponse.content)
                    } else {
                        Resource.Error("No orders found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load orders: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun getOrderById(orderId: Long): Resource<Order> {
        return try {
            val response = api.getOrderById(orderId)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Order not found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load order: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun acceptOrder(orderId: Long, estimatedDeliveryMinutes: Int): Resource<Order> {
        return try {
            val request = AcceptOrderRequest(estimatedDeliveryMinutes)
            val response = api.acceptOrder(orderId, request)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Failed to accept order")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to accept order: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun rejectOrder(orderId: Long, reason: String): Resource<Order> {
        return try {
            val request = RejectOrderRequest(reason)
            val response = api.rejectOrder(orderId, request)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Failed to reject order")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to reject order: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    // ✅ NEW: Dedicated methods for status transitions
    override suspend fun startPreparation(orderId: Long): Resource<Order> {
        return try {
            val response = api.startPreparation(orderId)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Failed to update status")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to start preparation: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun markReady(orderId: Long): Resource<Order> {
        return try {
            val response = api.markReady(orderId)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Failed to mark as ready")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to mark as ready: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun markOutForDelivery(orderId: Long): Resource<Order> {
        return try {
            val response = api.markOutForDelivery(orderId)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Failed to mark out for delivery")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to mark out for delivery: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun markDelivered(orderId: Long): Resource<Order> {
        return try {
            val response = api.markDelivered(orderId)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Failed to mark as delivered")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to mark as delivered: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    private fun parseErrorResponse(response: Response<*>): String {
        return try {
            response.errorBody()?.string()?.let { errorBody ->
                ErrorParser.parseError(errorBody)
            } ?: "Unknown server error"
        } catch (e: Exception) {
            "Error parsing server response"
        }
    }
}
