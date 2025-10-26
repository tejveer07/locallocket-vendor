package com.locallocket.vendor.data.model

import com.google.gson.annotations.SerializedName

// Login Request
data class LoginRequest(
    @SerializedName("emailOrPhone")
    val emailOrPhone: String,

    @SerializedName("password")
    val password: String
)

// Register Request
data class RegisterRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("shopName")
    val shopName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("description")
    val description: String? = null
)

// Auth Response
data class AuthResponse(
    @SerializedName("token")
    val token: String,

    @SerializedName("user")
    val user: VendorUser
)

// Vendor User
data class VendorUser(
    @SerializedName("id")
    val id: Long,

    @SerializedName("email")
    val email: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("vendor")
    val vendor: VendorInfo?
)

// Vendor Info
data class VendorInfo(
    @SerializedName("id")
    val id: Long,

    @SerializedName("shopName")
    val shopName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("description")
    val description: String?,

    @SerializedName("isActive")
    val isActive: Boolean,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String
)
