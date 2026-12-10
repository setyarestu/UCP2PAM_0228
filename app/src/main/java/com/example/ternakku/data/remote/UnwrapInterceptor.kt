package com.example.ternakku.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject

/**
 * Backend membungkus respons sebagai { success, message, data }.
 * Interceptor ini mengambil isi "data" supaya sesuai tipe di ApiService.
 * Respons tanpa field "data" (misalnya login) dibiarkan apa adanya.
 */
class UnwrapInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (!response.isSuccessful) return response
        val body = response.body ?: return response
        val teks = body.string()
        val hasil = try {
            val obj = JSONObject(teks)
            if (obj.has("data") && !obj.isNull("data")) obj.get("data").toString() else teks
        } catch (e: Exception) {
            teks
        }
        return response.newBuilder()
            .body(hasil.toResponseBody(body.contentType()))
            .build()
    }
}