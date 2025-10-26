package com.locallocket.vendor.domain.repository

import com.locallocket.vendor.data.model.AuthResponse
import com.locallocket.vendor.data.model.LoginRequest
import com.locallocket.vendor.data.model.RegisterRequest
import com.locallocket.vendor.util.Resource

interface AuthRepository {
    suspend fun login(request: LoginRequest): Resource<AuthResponse>
    suspend fun register(request: RegisterRequest): Resource<AuthResponse>
    suspend fun saveToken(token: String)
    suspend fun getToken(): String?
    suspend fun clearToken()
    suspend fun isLoggedIn(): Boolean
}
