package com.locallocket.vendor.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import java.math.BigDecimal

@Parcelize
data class Product(
    @SerializedName("id")
    val id: Long,

    @SerializedName("vendorId")
    val vendorId: Long,

    @SerializedName("vendorShopName")
    val vendorShopName: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String?,

    @SerializedName("price")
    val price: BigDecimal,

    @SerializedName("imageUrl")
    val imageUrl: String?,

    @SerializedName("stock")
    val stock: Int,

    @SerializedName("isActive")
    val isActive: Boolean,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String
) : Parcelable

// Create Product Request
data class CreateProductRequest(
    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String?,

    @SerializedName("price")
    val price: BigDecimal,

    @SerializedName("stock")
    val stock: Int,

    @SerializedName("imageUrl")
    val imageUrl: String? = null
)

// Update Product Request
data class UpdateProductRequest(
    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String?,

    @SerializedName("price")
    val price: BigDecimal,

    @SerializedName("stock")
    val stock: Int,

    @SerializedName("isActive")
    val isActive: Boolean,

    @SerializedName("imageUrl")
    val imageUrl: String? = null
)

// Update Stock Request
data class UpdateStockRequest(
    @SerializedName("stock")
    val stock: Int
)
