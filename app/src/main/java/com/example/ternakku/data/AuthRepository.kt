package com.example.ternakku.data

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.datamodel.LoginRequest

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<Unit> = try {
        val response = api.login(LoginRequest(email, password))
        tokenManager.saveToken(response.token)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
