package com.locallocket.vendor.data.api

import com.locallocket.vendor.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface VendorApi {

    // ============= Authentication =============
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/vendor/auth/signup")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    // ============= Products =============
    @GET("api/vendor/products")
    suspend fun getProducts(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<PagedResponse<Product>>

    @GET("api/vendor/products/{id}")
    suspend fun getProductById(@Path("id") productId: Long): Response<Product>

    @POST("api/vendor/products")
    suspend fun createProduct(@Body request: CreateProductRequest): Response<Product>

    @PUT("api/vendor/products/{id}")
    suspend fun updateProduct(
        @Path("id") productId: Long,
        @Body request: UpdateProductRequest
    ): Response<Product>

    @PATCH("api/vendor/products/{id}/stock")
    suspend fun updateStock(
        @Path("id") productId: Long,
        @Body request: UpdateStockRequest
    ): Response<Product>

    @DELETE("api/vendor/products/{id}")
    suspend fun deleteProduct(@Path("id") productId: Long): Response<Unit>

    // ============= Orders =============
    @GET("api/vendor/orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<PagedResponse<Order>>

    @GET("api/vendor/orders/{orderId}")
    suspend fun getOrderById(@Path("orderId") orderId: Long): Response<Order>

    @PUT("api/vendor/orders/{orderId}/accept")
    suspend fun acceptOrder(
        @Path("orderId") orderId: Long,
        @Body request: AcceptOrderRequest
    ): Response<Order>

    @PUT("api/vendor/orders/{orderId}/reject")
    suspend fun rejectOrder(
        @Path("orderId") orderId: Long,
        @Body request: RejectOrderRequest
    ): Response<Order>

    // ✅ NEW: Dedicated endpoints for each status transition
    @PUT("api/vendor/orders/{orderId}/start-preparation")
    suspend fun startPreparation(
        @Path("orderId") orderId: Long
    ): Response<Order>

    @PUT("api/vendor/orders/{orderId}/mark-ready")
    suspend fun markReady(
        @Path("orderId") orderId: Long
    ): Response<Order>

    @PUT("api/vendor/orders/{orderId}/out-for-delivery")
    suspend fun markOutForDelivery(
        @Path("orderId") orderId: Long
    ): Response<Order>

    @PUT("api/vendor/orders/{orderId}/mark-delivered")
    suspend fun markDelivered(
        @Path("orderId") orderId: Long
    ): Response<Order>

    // ============= Vendor Profile =============
    @GET("api/vendor/profile")
    suspend fun getVendorProfile(): Response<VendorInfo>

    @PUT("api/vendor/profile")
    suspend fun updateVendorProfile(@Body request: VendorInfo): Response<VendorInfo>

    companion object {
        const val BASE_URL = "https://locallocket-app-backend.onrender.com/"
//        const val BASE_URL = "http://192.168.29.127:8080/"
    }
}
