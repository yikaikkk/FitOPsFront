package com.fitops.data.repositories

import com.fitops.data.local.UserSessionManager
import com.fitops.data.remote.ApiService
import com.fitops.data.remote.LoginRequest
import com.fitops.data.remote.LoginResponse
import com.fitops.data.remote.RegisterRequest

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: UserSessionManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.code == 200 && response.data != null) {
                sessionManager.saveUserSession(
                    userId = response.data.userId,
                    name = response.data.name,
                    email = response.data.email,
                    token = response.data.token
                )
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.register(RegisterRequest(name, email, password))
            if (response.code == 200 && response.data != null) {
                sessionManager.saveUserSession(
                    userId = response.data.userId,
                    name = response.data.name,
                    email = response.data.email,
                    token = response.data.token
                )
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionManager.clearUserSession()
    }

    fun isLoggedIn() = sessionManager.isLoggedIn
    fun getUserName() = sessionManager.userName
    fun getUserEmail() = sessionManager.userEmail
    fun getUserId() = sessionManager.userId
}
