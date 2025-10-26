package com.locallocket.vendor.util

import com.google.gson.Gson
import com.locallocket.vendor.data.model.ErrorResponse

object ErrorParser {
    fun parseError(errorBody: String?): String {
        return try {
            if (errorBody.isNullOrBlank()) {
                return "Unknown error occurred"
            }
            val errorResponse = Gson().fromJson(errorBody, ErrorResponse::class.java)
            errorResponse.message ?: errorResponse.error ?: "Unknown error occurred"
        } catch (e: Exception) {
            "Failed to parse error: ${e.localizedMessage}"
        }
    }
}
