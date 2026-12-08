package com.example.ternakku.data.remote

import com.example.ternakku.datamodel.Katalog
import com.example.ternakku.datamodel.KatalogRequest
import com.example.ternakku.datamodel.LoginRequest
import com.example.ternakku.datamodel.LoginResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")                                  // SESUAIKAN
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("katalog")                                      // SESUAIKAN
    suspend fun getKatalog(): List<Katalog>

    @GET("katalog/{id}")
    suspend fun getKatalogById(@Path("id") id: Int): Katalog

    @POST("katalog")
    suspend fun createKatalog(@Body request: KatalogRequest): Katalog

    @PUT("katalog/{id}")
    suspend fun updateKatalog(@Path("id") id: Int, @Body request: KatalogRequest): Katalog

    @DELETE("katalog/{id}")
    suspend fun deleteKatalog(@Path("id") id: Int)
}
