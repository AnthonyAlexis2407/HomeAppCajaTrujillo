package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName

data class SimulationRequest(
    val monto: Double,
    val plazo: Int,
    val cuota: Double,
    val totalPagar: Double,
    val totalIntereses: Double
)

data class ComparacionSim(
    val id: String? = null,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("sim1_json")
    val sim1: SimulationRequest?,
    @SerializedName("sim2_json")
    val sim2: SimulationRequest?,
    @SerializedName("sim3_json")
    val sim3: SimulationRequest?,
    val fecha: String? = null
)
