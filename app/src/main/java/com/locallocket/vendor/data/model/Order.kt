package com.locallocket.vendor.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import java.math.BigDecimal

@Parcelize
data class Order(
    @SerializedName("id")
    val id: Long,

    @SerializedName("orderNumber")
    val orderNumber: String,

    @SerializedName("userId")
    val userId: Long,

    @SerializedName("customerName")
    val customerName: String,

    @SerializedName("customerPhone")
    val customerPhone: String,

    @SerializedName("vendorId")
    val vendorId: Long,

    @SerializedName("vendorShopName")
    val vendorShopName: String,

    @SerializedName("vendorAddress")
    val vendorAddress: String,

    @SerializedName("status")
    val status: String, // PENDING, ACCEPTED, CONFIRMED, PREPARING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED, REJECTED

    @SerializedName("deliveryAddress")
    val deliveryAddress: String,

    @SerializedName("deliveryLatitude")
    val deliveryLatitude: Double?,

    @SerializedName("deliveryLongitude")
    val deliveryLongitude: Double?,

    @SerializedName("specialInstructions")
    val specialInstructions: String?,

    @SerializedName("items")
    val items: List<OrderItem>,

    @SerializedName("subtotal")
    val subtotal: BigDecimal,

    @SerializedName("platformFee")
    val platformFee: BigDecimal,

    @SerializedName("deliveryFee")
    val deliveryFee: BigDecimal,

    @SerializedName("totalAmount")
    val totalAmount: BigDecimal,

    @SerializedName("totalItems")
    val totalItems: Int,

    @SerializedName("paymentMethod")
    val paymentMethod: String?,

    @SerializedName("paymentStatus")
    val paymentStatus: String?,

    @SerializedName("paymentCompletedAt")
    val paymentCompletedAt: String?,

    // New timestamp fields
    @SerializedName("estimatedDeliveryTime")
    val estimatedDeliveryTime: String?,

    @SerializedName("acceptedAt")
    val acceptedAt: String?,

    @SerializedName("rejectedAt")
    val rejectedAt: String?,

    @SerializedName("rejectionReason")
    val rejectionReason: String?,

    @SerializedName("deliveredAt")
    val deliveredAt: String?,

    @SerializedName("cancelledAt")
    val cancelledAt: String?,

    @SerializedName("cancellationReason")
    val cancellationReason: String?,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String
) : Parcelable

@Parcelize
data class OrderItem(
    @SerializedName("id")
    val id: Long,

    @SerializedName("productId")
    val productId: Long,

    @SerializedName("productName")
    val productName: String,

    @SerializedName("productDescription")
    val productDescription: String?,

    @SerializedName("productImageUrl")
    val productImageUrl: String?,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("priceAtTime")
    val priceAtTime: BigDecimal,

    @SerializedName("totalPrice")
    val totalPrice: BigDecimal
) : Parcelable

// Accept Order Request
data class AcceptOrderRequest(
    @SerializedName("estimatedDeliveryMinutes")
    val estimatedDeliveryMinutes: Int
)

// Reject Order Request
data class RejectOrderRequest(
    @SerializedName("reason")
    val reason: String
)

// Update Order Status Request
data class UpdateOrderStatusRequest(
    @SerializedName("status")
    val status: String,

    @SerializedName("reason")
    val reason: String? = null
)

// Order Statistics
data class OrderStatistics(
    @SerializedName("totalOrders")
    val totalOrders: Int,

    @SerializedName("pendingOrders")
    val pendingOrders: Int,

    @SerializedName("confirmedOrders")
    val confirmedOrders: Int,

    @SerializedName("completedOrders")
    val completedOrders: Int,

    @SerializedName("totalRevenue")
    val totalRevenue: BigDecimal,

    @SerializedName("todayRevenue")
    val todayRevenue: BigDecimal,

    @SerializedName("todayOrders")
    val todayOrders: Int
)
