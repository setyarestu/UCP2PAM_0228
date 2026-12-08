package com.example.ternakku.data.remote

import com.example.ternakku.datamodel.LoginRequest
import com.example.ternakku.datamodel.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}
