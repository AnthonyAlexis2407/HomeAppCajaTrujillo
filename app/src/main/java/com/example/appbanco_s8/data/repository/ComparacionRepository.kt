package com.example.appbanco_s8.data.repository

import com.example.appbanco_s8.data.model.ComparacionSim
import com.example.appbanco_s8.data.remote.RetrofitClient
import retrofit2.Response

class ComparacionRepository {
    private val api = RetrofitClient.api

    suspend fun getComparaciones(token: String, userId: String): Result<List<ComparacionSim>> {
        return try {
            val response = api.getComparaciones("Bearer $token", "eq.$userId")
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
