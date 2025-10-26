package com.locallocket.vendor.data.repository

import com.locallocket.vendor.data.api.VendorApi
import com.locallocket.vendor.data.model.*
import com.locallocket.vendor.domain.repository.ProductRepository
import com.locallocket.vendor.util.ErrorParser
import com.locallocket.vendor.util.Resource
import retrofit2.Response
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: VendorApi
) : ProductRepository {

    override suspend fun getProducts(page: Int, size: Int): Resource<List<Product>> {
        return try {
            val response = api.getProducts(page, size)
            when {
                response.isSuccessful -> {
                    val pagedResponse = response.body()
                    if (pagedResponse != null) {
                        Resource.Success(pagedResponse.content)
                    } else {
                        Resource.Error("No products found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load products: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun getProductById(productId: Long): Resource<Product> {
        return try {
            val response = api.getProductById(productId)
            when {
                response.isSuccessful -> {
                    val product = response.body()
                    if (product != null) {
                        Resource.Success(product)
                    } else {
                        Resource.Error("Product not found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load product: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun createProduct(request: CreateProductRequest): Resource<Product> {
        return try {
            val response = api.createProduct(request)
            when {
                response.isSuccessful -> {
                    val product = response.body()
                    if (product != null) {
                        Resource.Success(product)
                    } else {
                        Resource.Error("Failed to create product")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to create product: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun updateProduct(productId: Long, request: UpdateProductRequest): Resource<Product> {
        return try {
            val response = api.updateProduct(productId, request)
            when {
                response.isSuccessful -> {
                    val product = response.body()
                    if (product != null) {
                        Resource.Success(product)
                    } else {
                        Resource.Error("Failed to update product")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to update product: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun updateStock(productId: Long, stock: Int): Resource<Product> {
        return try {
            val response = api.updateStock(productId, UpdateStockRequest(stock))
            when {
                response.isSuccessful -> {
                    val product = response.body()
                    if (product != null) {
                        Resource.Success(product)
                    } else {
                        Resource.Error("Failed to update stock")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to update stock: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun deleteProduct(productId: Long): Resource<Unit> {
        return try {
            val response = api.deleteProduct(productId)
            when {
                response.isSuccessful -> {
                    Resource.Success(Unit)
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to delete product: $errorMessage")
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
