package com.example.appmobilcajatrujillo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmobilcajatrujillo.data.model.Cuenta
import com.example.appmobilcajatrujillo.data.model.Transaccion
import com.example.appmobilcajatrujillo.data.repository.CuentaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository = CuentaRepository()

    private val _cuentas = MutableStateFlow<DataUiState<List<Cuenta>>>(DataUiState.Loading)
    val cuentas: StateFlow<DataUiState<List<Cuenta>>> = _cuentas

    private val _transacciones = MutableStateFlow<DataUiState<List<Transaccion>>>(DataUiState.Loading)
    val transacciones: StateFlow<DataUiState<List<Transaccion>>> = _transacciones

    val ingresosMes: Double
        get() = when (val s = _transacciones.value) {
            is DataUiState.Success -> s.data.filter { !it.esDebito() }.sumOf { it.monto }
            else -> 0.0
        }

    val gastosMes: Double
        get() = when (val s = _transacciones.value) {
            is DataUiState.Success -> s.data.filter { it.esDebito() }.sumOf { it.monto }
            else -> 0.0
        }

    fun cargarDatos(token: String) {
        viewModelScope.launch {
            _cuentas.value = DataUiState.Loading
            val resCuentas = repository.getCuentas(token)
            
            if (resCuentas.isSuccess) {
                val listaCuentas = resCuentas.getOrNull() ?: emptyList()
                _cuentas.value = DataUiState.Success(listaCuentas)
                
                val corriente = listaCuentas.firstOrNull { it.tipo == "corriente" } ?: listaCuentas.firstOrNull()
                if (corriente != null) {
                    _transacciones.value = DataUiState.Loading
                    val resTx = repository.getTransacciones(token, corriente.id)
                    _transacciones.value = if (resTx.isSuccess) {
                        DataUiState.Success(resTx.getOrNull() ?: emptyList())
                    } else {
                        DataUiState.Error(resTx.exceptionOrNull()?.message ?: "Error al cargar movimientos")
                    }
                }
            } else {
                _cuentas.value = DataUiState.Error(resCuentas.exceptionOrNull()?.message ?: "Error al cargar cuentas")
            }
        }
    }
}
