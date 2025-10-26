package com.locallocket.vendor.data.repository

import com.locallocket.vendor.data.api.VendorApi
import com.locallocket.vendor.data.model.AuthResponse
import com.locallocket.vendor.data.model.LoginRequest
import com.locallocket.vendor.data.model.RegisterRequest
import com.locallocket.vendor.domain.repository.AuthRepository
import com.locallocket.vendor.util.ErrorParser
import com.locallocket.vendor.util.Resource
import com.locallocket.vendor.util.TokenManager
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: VendorApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(request: LoginRequest): Resource<AuthResponse> {
        return try {
            val response = api.login(request)
            when {
                response.isSuccessful -> {
                    val authResponse = response.body()
                    if (authResponse != null) {
                        saveToken(authResponse.token)
                        Resource.Success(authResponse)
                    } else {
                        Resource.Error("Login failed: Empty response")
                    }
                }
                else -> {
                    val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                    Resource.Error("Login failed: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun register(request: RegisterRequest): Resource<AuthResponse> {
        return try {
            val response = api.register(request)
            when {
                response.isSuccessful -> {
                    val authResponse = response.body()
                    if (authResponse != null) {
                        saveToken(authResponse.token)
                        Resource.Success(authResponse)
                    } else {
                        Resource.Error("Registration failed: Empty response")
                    }
                }
                else -> {
                    val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                    Resource.Error("Registration failed: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun saveToken(token: String) {
        tokenManager.saveToken(token)
    }

    override suspend fun getToken(): String? {
        return tokenManager.getToken()
    }

    override suspend fun clearToken() {
        tokenManager.clearToken()
    }

    override suspend fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank()
    }
}
