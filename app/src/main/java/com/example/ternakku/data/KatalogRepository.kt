package com.example.ternakku.data

import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.datamodel.Katalog
import com.example.ternakku.datamodel.KatalogRequest
import com.example.ternakku.util.safeCall

class KatalogRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Katalog>> = safeCall { api.getKatalog() }

    suspend fun getById(id: Int): Result<Katalog> = safeCall { api.getKatalogById(id) }

    suspend fun create(request: KatalogRequest): Result<Katalog> =
        safeCall { api.createKatalog(request) }

    suspend fun update(id: Int, request: KatalogRequest): Result<Katalog> =
        safeCall { api.updateKatalog(id, request) }

    suspend fun delete(id: Int): Result<Unit> = safeCall { api.deleteKatalog(id) }
}
