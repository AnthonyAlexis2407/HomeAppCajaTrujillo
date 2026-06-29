package com.example.appmobilcajatrujillo.data.repository

import com.example.appmobilcajatrujillo.data.model.Prestamo
import com.example.appmobilcajatrujillo.data.model.SolicitudPrestamo
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient

class PrestamoRepository {
    private val api get() = RetrofitClient.getApi()

    suspend fun getPrestamos(token: String): Result<List<Prestamo>> = try {
        val r = api.getPrestamos("Bearer $token")
        if (r.isSuccessful) Result.success(r.body() ?: emptyList())
        else Result.failure(Exception("Error ${r.code()}"))
    } catch (e: Exception) { Result.failure(e) }

    suspend fun solicitarPrestamo(token: String, solicitud: SolicitudPrestamo): Result<SolicitudPrestamo> = try {
        val r = api.postSolicitudPrestamo("Bearer $token", body = solicitud)
        if (r.isSuccessful && r.body() != null) {
            Result.success(r.body()!!)
        } else {
            Result.failure(Exception("Error al solicitar préstamo: ${r.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getSolicitudes(token: String, userId: String): Result<List<SolicitudPrestamo>> = try {
        val r = api.getSolicitudesPrestamo("Bearer $token")
        if (r.isSuccessful) Result.success(r.body() ?: emptyList())
        else Result.failure(Exception("Error ${r.code()}"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}
