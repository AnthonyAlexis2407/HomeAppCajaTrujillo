package com.example.appmobilcajatrujillo.data.repository

import com.example.appmobilcajatrujillo.data.model.ComparacionSim
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient
import retrofit2.Response

class ComparacionRepository {
    private val api get() = RetrofitClient.getApi()

    suspend fun getComparaciones(token: String, userId: String): Result<List<ComparacionSim>> {
        return try {
            val response = api.getComparaciones("Bearer $token")
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener comparaciones: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveComparacion(token: String, comparacion: ComparacionSim): Result<ComparacionSim> {
        return try {
            val response = api.postComparacion("Bearer $token", body = comparacion)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!![0])
            } else {
                Result.failure(Exception("Error al guardar comparación: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
