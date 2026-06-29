package com.example.appmobilcajatrujillo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Petición de login del cliente.
 * Envía { "numero_documento": "...", "password": "..." }
 * al endpoint POST /cliente/login
 */
data class LoginRequest(
    @SerializedName("numero_documento") val numeroDocumento: String,
    val password: String
)

/**
 * Respuesta del login del cliente.
 * El backend devuelve:
 * {
 *   "access_token": "...",
 *   "token_type": "bearer",
 *   "cliente": { id, cod_cliente, numero_documento, nombres, apellidos, email, telefono, ... }
 * }
 */
data class AuthResponse(
    @SerializedName("access_token") val accessToken: String = "",
    @SerializedName("token_type") val tokenType: String = "",
    @SerializedName("cliente") val user: UserData? = null,
    val error: String? = null,
    @SerializedName("error_description") val errorDescription: String? = null,
    val detail: String? = null  // FastAPI devuelve "detail" en errores HTTP
)

/**
 * Datos del cliente autenticado.
 * Coincide con el schema ClienteOut del backend.
 */
data class UserData(
    val id: String = "",
    @SerializedName("cod_cliente") val codCliente: String? = null,
    @SerializedName("numero_documento") val numeroDocumento: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val email: String? = null,
    val telefono: String? = null,
    val direccion: String? = null,
    val genero: String? = null
) {
    val userId: String get() = id
    /** Nombre completo para mostrar en la UI */
    val nombreCompleto: String get() = "$nombres $apellidos".trim()
}
