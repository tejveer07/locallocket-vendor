package com.locallocket.vendor.util

object Constants {
    const val BASE_URL = "https://locallocket-app-backend.onrender.com/"
    const val DATASTORE_NAME = "vendor_preferences"
    const val TOKEN_KEY = "auth_token"

    // Order Status
    const val ORDER_STATUS_PENDING = "PENDING"
    const val ORDER_STATUS_ACCEPTED = "ACCEPTED"
    const val ORDER_STATUS_CONFIRMED = "CONFIRMED"  // Keep for backward compatibility
    const val ORDER_STATUS_PREPARING = "INPROGRESS"  // ✅ Changed from PREPARING to INPROGRESS
    const val ORDER_STATUS_READY = "READY"  // ✅ Added READY status
    const val ORDER_STATUS_OUT_FOR_DELIVERY = "OUTFORDELIVERY"  // ✅ Changed from OUT_FOR_DELIVERY
    const val ORDER_STATUS_DELIVERED = "DELIVERED"
    const val ORDER_STATUS_CANCELLED = "CANCELLED"
    const val ORDER_STATUS_REJECTED = "REJECTED"
}
