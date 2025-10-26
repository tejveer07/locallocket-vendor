package com.locallocket.vendor.domain.repository

import com.locallocket.vendor.data.model.*
import com.locallocket.vendor.util.Resource

interface ProductRepository {
    suspend fun getProducts(page: Int = 0, size: Int = 20): Resource<List<Product>>
    suspend fun getProductById(productId: Long): Resource<Product>
    suspend fun createProduct(request: CreateProductRequest): Resource<Product>
    suspend fun updateProduct(productId: Long, request: UpdateProductRequest): Resource<Product>
    suspend fun updateStock(productId: Long, stock: Int): Resource<Product>
    suspend fun deleteProduct(productId: Long): Resource<Unit>
}
