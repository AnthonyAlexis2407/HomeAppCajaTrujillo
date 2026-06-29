
package com.example.appmobilcajatrujillo.data.repository

import com.example.appmobilcajatrujillo.data.model.Tarjeta
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient

class TarjetaRepository {
    private val api get() = RetrofitClient.getApi()

    suspend fun getTarjetas(token: String): Result<List<Tarjeta>> = try {
        val r = api.getTarjetas("Bearer $token")
        if (r.isSuccessful) Result.success(r.body() ?: emptyList())
        else Result.failure(Exception("Error ${r.code()}"))
    } catch (e: Exception) { Result.failure(e) }
}