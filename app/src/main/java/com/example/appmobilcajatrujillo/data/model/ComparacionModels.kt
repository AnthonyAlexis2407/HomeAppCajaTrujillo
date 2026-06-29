package com.example.appmobilcajatrujillo.data.model

import com.google.gson.annotations.SerializedName

data class SimulationRequest(
    val monto: Double,
    val plazo: Int,
    val cuota: Double,
    val totalPagar: Double,
    val totalIntereses: Double
)

/**
 * Modelo para las comparaciones de préstamos.
 * Sirve tanto para enviar (ComparacionSimIn) como para recibir (ComparacionSimOut).
 * El backend extrae el cliente_id automáticamente del token.
 */
data class ComparacionSim(
    val id: String? = null,
    // userId ya no se envía al backend porque se lee del token Bearer
    @SerializedName("sim1_json")
    val sim1: SimulationRequest?,
    @SerializedName("sim2_json")
    val sim2: SimulationRequest?,
    @SerializedName("sim3_json")
    val sim3: SimulationRequest?,
    val fecha: String? = null
)
