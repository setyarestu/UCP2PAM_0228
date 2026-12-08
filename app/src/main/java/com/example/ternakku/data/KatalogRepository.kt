package com.example.ternakku.data

import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.datamodel.Katalog
import com.example.ternakku.datamodel.KatalogRequest

class KatalogRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Katalog>> = runCatching { api.getKatalog() }

    suspend fun getById(id: Int): Result<Katalog> = runCatching { api.getKatalogById(id) }

    suspend fun create(request: KatalogRequest): Result<Katalog> =
        runCatching { api.createKatalog(request) }

    suspend fun update(id: Int, request: KatalogRequest): Result<Katalog> =
        runCatching { api.updateKatalog(id, request) }

    suspend fun delete(id: Int): Result<Unit> = runCatching { api.deleteKatalog(id) }
}
