package com.example.ternakku.data

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.datamodel.LoginRequest
import com.example.ternakku.util.safeCall
import retrofit2.HttpException

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<Unit> {
        val result = safeCall {
            try {
                api.login(LoginRequest(email, password))
            } catch (e: HttpException) {
                if (e.code() == 400 || e.code() == 401 || e.code() == 404) {
                    throw IllegalArgumentException("Email atau password salah")
                }
                throw e
            }
        }
        return result.fold(
            onSuccess = {
                tokenManager.saveToken(it.token)
                Result.success(Unit)
            },
            onFailure = { Result.failure(it) }
        )
    }
}
