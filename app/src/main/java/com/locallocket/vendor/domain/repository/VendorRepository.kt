package com.locallocket.vendor.domain.repository

import com.locallocket.vendor.data.model.VendorInfo
import com.locallocket.vendor.util.Resource

interface VendorRepository {
    suspend fun getVendorProfile(): Resource<VendorInfo>
    suspend fun updateVendorProfile(vendorInfo: VendorInfo): Resource<VendorInfo>
}
