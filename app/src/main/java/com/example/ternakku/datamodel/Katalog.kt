package com.example.ternakku.datamodel

data class Katalog(
    val id: Int? = null,
    val nama: String = "",         // SESUAIKAN
    val jenis: String = "",        // SESUAIKAN
    val harga: Int = 0,            // SESUAIKAN
    val deskripsi: String = ""     // SESUAIKAN
)

data class KatalogRequest(
    val nama: String,
    val jenis: String,
    val harga: Int,
    val deskripsi: String
)
