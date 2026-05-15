package com.example.appbanco_s8.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.model.Prestamo
import com.example.appbanco_s8.data.model.SolicitudPrestamo
import com.example.appbanco_s8.data.repository.PrestamoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PrestamoViewModel : ViewModel() {
    private val repository = PrestamoRepository()

    private val _prestamos = MutableStateFlow<DataUiState<List<Prestamo>>>(DataUiState.Loading)
    val prestamos: StateFlow<DataUiState<List<Prestamo>>> = _prestamos

    private val _solicitudes = MutableStateFlow<DataUiState<List<SolicitudPrestamo>>>(DataUiState.Loading)
    val solicitudes: StateFlow<DataUiState<List<SolicitudPrestamo>>> = _solicitudes

    var formMonto by mutableStateOf("")
    var formPlazo by mutableStateOf("")
    var formTipo  by mutableStateOf("Personal")
    var formDni   by mutableStateOf("")

    fun cargarDatos(token: String, userId: String) {
        viewModelScope.launch {
            _prestamos.value = DataUiState.Loading
            repository.getPrestamos(token)
                .onSuccess { _prestamos.value = DataUiState.Success(it) }
                .onFailure { _prestamos.value = DataUiState.Error(it.message ?: "Error") }

            _solicitudes.value = DataUiState.Loading
            repository.getSolicitudes(token, userId)
                .onSuccess { _solicitudes.value = DataUiState.Success(it) }
                .onFailure { _solicitudes.value = DataUiState.Error(it.message ?: "Error") }
        }
    }

    fun enviarSolicitud(token: String, userId: String, onComplete: (SolicitudPrestamo) -> Unit) {
        val monto = formMonto.toDoubleOrNull() ?: return
        val plazo = formPlazo.toIntOrNull() ?: return
        if (formDni.isBlank()) return

        val solicitud = SolicitudPrestamo(
            userId = userId,
            monto = monto,
            plazoMeses = plazo,
            tipo = formTipo,
            dni = formDni
        )

        viewModelScope.launch {
            repository.solicitarPrestamo(token, solicitud)
                .onSuccess {
                    cargarDatos(token, userId)
                    onComplete(it)
                    limpiarFormulario()
                }
        }
    }

    private fun limpiarFormulario() {
        formMonto = ""; formPlazo = ""; formDni = ""
    }
}
