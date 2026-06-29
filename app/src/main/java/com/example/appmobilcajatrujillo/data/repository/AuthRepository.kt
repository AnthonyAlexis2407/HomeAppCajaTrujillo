package com.example.appmobilcajatrujillo.data.repository

import com.example.appmobilcajatrujillo.data.model.AuthResponse
import com.example.appmobilcajatrujillo.data.model.LoginRequest
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient

class AuthRepository {

    suspend fun login(numeroDocumento: String, password: String): Result<AuthResponse> {
        return try {
            val api = RetrofitClient.getAuthApi()
            val response = api.login(body = LoginRequest(numeroDocumento, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.error != null) {
                    Result.failure(Exception(body.errorDescription ?: "Error de autenticación"))
                } else {
                    // Guardar el token para las siguientes peticiones autenticadas
                    RetrofitClient.authToken = body.accessToken
                    Result.success(body)
                }
            } else {
                // Intentar leer el mensaje de error del backend (campo "detail")
                val errorBody = response.errorBody()?.string()
                val errorMsg = try {
                    val gson = com.google.gson.Gson()
                    val errorResponse = gson.fromJson(errorBody, AuthResponse::class.java)
                    errorResponse.detail ?: "Credenciales incorrectas"
                } catch (_: Exception) {
                    "Credenciales incorrectas o error de servidor"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
