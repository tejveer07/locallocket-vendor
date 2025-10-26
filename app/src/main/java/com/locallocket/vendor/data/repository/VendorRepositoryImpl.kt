package com.locallocket.vendor.data.repository

import com.locallocket.vendor.data.api.VendorApi
import com.locallocket.vendor.data.model.VendorInfo
import com.locallocket.vendor.domain.repository.VendorRepository
import com.locallocket.vendor.util.ErrorParser
import com.locallocket.vendor.util.Resource
import retrofit2.Response
import javax.inject.Inject

class VendorRepositoryImpl @Inject constructor(
    private val api: VendorApi
) : VendorRepository {

    override suspend fun getVendorProfile(): Resource<VendorInfo> {
        return try {
            val response = api.getVendorProfile()
            when {
                response.isSuccessful -> {
                    val vendorInfo = response.body()
                    if (vendorInfo != null) {
                        Resource.Success(vendorInfo)
                    } else {
                        Resource.Error("Failed to load profile")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load profile: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun updateVendorProfile(vendorInfo: VendorInfo): Resource<VendorInfo> {
        return try {
            val response = api.updateVendorProfile(vendorInfo)
            when {
                response.isSuccessful -> {
                    val updatedInfo = response.body()
                    if (updatedInfo != null) {
                        Resource.Success(updatedInfo)
                    } else {
                        Resource.Error("Failed to update profile")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to update profile: $errorMessage")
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
