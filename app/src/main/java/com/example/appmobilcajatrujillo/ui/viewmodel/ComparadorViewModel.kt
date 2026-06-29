package com.example.appmobilcajatrujillo.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmobilcajatrujillo.data.model.ComparacionSim
import com.example.appmobilcajatrujillo.data.model.SimulationRequest
import com.example.appmobilcajatrujillo.data.repository.ComparacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.pow

class ComparadorViewModel : ViewModel() {
    private val repository = ComparacionRepository()

    private val _historial = MutableStateFlow<DataUiState<List<ComparacionSim>>>(DataUiState.Loading)
    val historial: StateFlow<DataUiState<List<ComparacionSim>>> = _historial

    var sim1Monto by mutableStateOf("1000")
    var sim1Plazo by mutableStateOf("12")

    var sim2Monto by mutableStateOf("2000")
    var sim2Plazo by mutableStateOf("12")

    var sim3Monto by mutableStateOf("3000")
    var sim3Plazo by mutableStateOf("12")

    val tem = 0.03

    private fun calcularCuota(monto: Double, plazo: Int): Double {
        if (monto <= 0 || plazo <= 0) return 0.0
        return (monto * tem) / (1 - (1 + tem).pow(-plazo))
    }

    fun getSimulation(montoStr: String, plazoStr: String): SimulationRequest {
        val monto = montoStr.toDoubleOrNull() ?: 0.0
        val plazo = plazoStr.toIntOrNull() ?: 0
        val cuota = calcularCuota(monto, plazo)
        val totalPagar = cuota * plazo
        val totalIntereses = totalPagar - monto
        return SimulationRequest(monto, plazo, cuota, totalPagar, totalIntereses)
    }

    fun cargarHistorial(token: String, userId: String) {
        viewModelScope.launch {
            _historial.value = DataUiState.Loading
            repository.getComparaciones(token, userId)
                .onSuccess { _historial.value = DataUiState.Success(it) }
                .onFailure { _historial.value = DataUiState.Error(it.message ?: "Error desconocido") }
        }
    }

    fun guardarComparacion(token: String, userId: String, onSuccess: () -> Unit) {
        val sim1 = getSimulation(sim1Monto, sim1Plazo)
        val sim2 = getSimulation(sim2Monto, sim2Plazo)
        val sim3 = getSimulation(sim3Monto, sim3Plazo)

        val comparacion = ComparacionSim(
            sim1 = if (sim1.monto > 0) sim1 else null,
            sim2 = if (sim2.monto > 0) sim2 else null,
            sim3 = if (sim3.monto > 0) sim3 else null
        )

        viewModelScope.launch {
            repository.saveComparacion(token, comparacion)
                .onSuccess {
                    cargarHistorial(token, userId)
                    onSuccess()
                }
        }
    }
}
