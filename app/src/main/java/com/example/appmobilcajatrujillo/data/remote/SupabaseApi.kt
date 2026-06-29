package com.example.appmobilcajatrujillo.data.remote

import com.example.appmobilcajatrujillo.data.model.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface SupabaseApi {

    @GET("cliente/cuentas")
    suspend fun getCuentas(
        @Header("Authorization") token: String
    ): Response<List<Cuenta>>

    @GET("cliente/movimientos")
    suspend fun getTransacciones(
        @Header("Authorization") token: String
    ): Response<List<Transaccion>>

    @GET("cliente/cuentas")
    suspend fun getCuentaAhorro(
        @Header("Authorization") token: String
    ): Response<List<CuentaAhorro>>

    @GET("cliente/tarjetas")
    suspend fun getTarjetas(
        @Header("Authorization") token: String
    ): Response<List<Tarjeta>>

    @GET("cliente/creditos")
    suspend fun getPrestamos(
        @Header("Authorization") token: String
    ): Response<List<Prestamo>>

    @GET("cliente/pagos")
    suspend fun getPagos(
        @Header("Authorization") token: String
    ): Response<List<Pago>>

    @GET("cliente/comparaciones")
    suspend fun getComparaciones(
        @Header("Authorization") token: String
    ): Response<List<ComparacionSim>>

    @retrofit2.http.POST("cliente/comparaciones")
    suspend fun postComparacion(
        @Header("Authorization") token: String,
        @retrofit2.http.Body     body: ComparacionSim
    ): Response<List<ComparacionSim>>

    @retrofit2.http.POST("cliente/solicitudes")
    suspend fun postSolicitudPrestamo(
        @Header("Authorization") token: String,
        @retrofit2.http.Body     body: SolicitudPrestamo
    ): Response<SolicitudPrestamo>

    @GET("cliente/solicitudes")
    suspend fun getSolicitudesPrestamo(
        @Header("Authorization") token: String
    ): Response<List<SolicitudPrestamo>>
}
