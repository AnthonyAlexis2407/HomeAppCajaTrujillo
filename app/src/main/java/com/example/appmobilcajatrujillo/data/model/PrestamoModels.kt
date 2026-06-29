package com.example.appmobilcajatrujillo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Crédito activo del cliente.
 * Coincide con CreditoOut del backend.
 */
data class Prestamo(
    val id: String = "",
    @SerializedName("cod_cuenta_credito")
    val numeroEnmascarado: String = "",
    @SerializedName("producto")
    val tipo: String? = "",
    @SerializedName("monto_desembolsado")
    val capitalTotal: Double? = 0.0,
    @SerializedName("saldo_capital")
    val capitalPendiente: Double? = 0.0,
    @SerializedName("saldo_total")
    val saldoTotal: Double? = 0.0,
    @SerializedName("cuotas_pagadas")
    val cuotaNumero: Int? = 0,
    @SerializedName("cuotas_total")
    val cuotasTotal: Int? = 0,
    @SerializedName("fecha_desembolso")
    val fechaLimite: String? = "", // Mantenemos nombre para compatibilidad UI
    val tea: Double? = 0.0,
    val estado: String? = "",
    @SerializedName("dias_mora")
    val diasMora: Int? = 0
) {
    // Calculamos campos que la UI espera si no vienen del backend
    val capitalCuota: Double get() = if (cuotasTotal != null && cuotasTotal > 0 && capitalTotal != null) capitalTotal / cuotasTotal else 0.0
    val interesesCuota: Double get() = 0.0
    val segurosCuota: Double get() = 0.0
    
    fun totalCuota() = capitalCuota + interesesCuota + segurosCuota
    fun progreso(): Float {
        val capTotal = capitalTotal ?: 0.0
        val capPend = capitalPendiente ?: 0.0
        return (1.0 - (if (capTotal > 0.0) capPend / capTotal else 0.0)).coerceIn(0.0, 1.0).toFloat()
    }
}

/**
 * Solicitud de crédito enviada por el cliente.
 * Para enviar POST, usamos los campos requeridos por SolicitudClienteIn del backend.
 * Para recibir (GET), recibimos los campos de SolicitudClienteOut.
 */
data class SolicitudPrestamo(
    val id: String? = null,
    @SerializedName("numero_expediente")
    val numeroExpediente: String? = null,
    
    // Campos para envío
    @SerializedName("monto_solicitado")
    val monto: Double,
    @SerializedName("plazo_meses")
    val plazoMeses: Int,
    @SerializedName("tipo_negocio")
    val tipo: String = "personal",
    @SerializedName("ingresos_mensuales")
    val ingresosMensuales: Double? = null,
    @SerializedName("proposito")
    val proposito: String? = null,
    @SerializedName("numero_documento")
    val dni: String? = null,

    // Campos de respuesta
    val estado: String = "enviado",
    @SerializedName("created_at")
    val createdAt: String? = null
)
