package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.util.SessionEvents
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.token.first() }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) addHeader("Authorization", "Bearer $token")
        }.build()

        val response = chain.proceed(request)

        val isLoginCall = request.url.encodedPath.contains("login")   // SESUAIKAN dengan path login
        if (response.code == 401 && !isLoginCall) {
            runBlocking { tokenManager.clearToken() }
            SessionEvents.notifyUnauthorized()
        }
        return response
    }
}
