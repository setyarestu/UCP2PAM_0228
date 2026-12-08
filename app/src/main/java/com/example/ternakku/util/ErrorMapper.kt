package com.example.ternakku.util

import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        400 -> "Permintaan tidak valid (400)"
        401 -> "Sesi habis atau tidak berwenang, silakan login ulang (401)"
        403 -> "Akses ditolak (403)"
        404 -> "Data tidak ditemukan (404)"
        in 500..599 -> "Server bermasalah (${code()})"
        else -> "Terjadi kesalahan (${code()})"
    }
    is IOException -> "Tidak dapat terhubung ke server. Periksa koneksi dan alamat backend."
    else -> message ?: "Terjadi kesalahan"
}

suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(Exception(e.toUserMessage(), e))
}
