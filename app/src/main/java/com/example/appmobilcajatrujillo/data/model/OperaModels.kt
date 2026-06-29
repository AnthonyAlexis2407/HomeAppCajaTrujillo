package com.example.appmobilcajatrujillo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Tarjeta del cliente.
 * Coincide con TarjetaOut del backend.
 */
data class Tarjeta(
    val id: String = "",
    @SerializedName("numero_enmascarado")
    val numeroEnmascarado: String = "",
    val marca: String? = "",
    @SerializedName("linea_credito")
    val lineaCredito: Double? = 0.0,
    @SerializedName("saldo_utilizado")
    val saldoUtilizado: Double? = 0.0,
    @SerializedName("fecha_corte")
    val fechaCorte: String? = "",
    @SerializedName("fecha_pago")
    val fechaPago: String? = "",
    val estado: String? = "activa"
) {
    fun estaApagada() = estado == "apagada" || estado == "inactiva" || estado == "bloqueada"
    
    // Calculamos el saldo disponible si la UI lo necesita
    val saldoDisponible: Double get() {
        val linea = lineaCredito ?: 0.0
        val usado = saldoUtilizado ?: 0.0
        return (linea - usado).coerceAtLeast(0.0)
    }
}

/**
 * Historial de pagos de servicios.
 * Coincide con PagoOut del backend.
 */
data class Pago(
    val id: String = "",
    @SerializedName("user_id")
    val userId: String? = "",
    val servicio: String = "",
    @SerializedName("numero_contrato")
    val numeroContrato: String = "",
    val monto: Double = 0.0,
    val estado: String = "",
    val fecha: String = ""
)