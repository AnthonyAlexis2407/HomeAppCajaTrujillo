
package com.example.appmobilcajatrujillo.data.repository

import com.example.appmobilcajatrujillo.data.model.Pago
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient

class PagoRepository {
    private val api get() = RetrofitClient.getApi()

    suspend fun getPagos(token: String): Result<List<Pago>> = try {
        val r = api.getPagos("Bearer $token")
        if (r.isSuccessful) Result.success(r.body() ?: emptyList())
        else Result.failure(Exception("Error ${r.code()}"))
    } catch (e: Exception) { Result.failure(e) }
}