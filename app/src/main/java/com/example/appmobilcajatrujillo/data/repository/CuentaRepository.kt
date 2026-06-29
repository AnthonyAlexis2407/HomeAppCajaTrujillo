package com.example.appmobilcajatrujillo.data.repository

import com.example.appmobilcajatrujillo.data.model.Cuenta
import com.example.appmobilcajatrujillo.data.model.CuentaAhorro
import com.example.appmobilcajatrujillo.data.model.Transaccion
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient

class CuentaRepository {
    private val api get() = RetrofitClient.getApi()

    suspend fun getCuentas(token: String): Result<List<Cuenta>> {
        return try {
            val response = api.getCuentas("Bearer $token")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al obtener cuentas: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTransacciones(token: String, cuentaId: String): Result<List<Transaccion>> {
        return try {
            val response = api.getTransacciones("Bearer $token")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al obtener transacciones: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCuentaAhorro(token: String): Result<CuentaAhorro?> {
        return try {
            val response = api.getCuentaAhorro("Bearer $token")
            if (response.isSuccessful) {
                Result.success(response.body()?.firstOrNull())
            } else {
                Result.failure(Exception("Error al obtener cuenta de ahorro: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
