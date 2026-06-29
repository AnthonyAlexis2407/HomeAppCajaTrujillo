package com.example.appmobilcajatrujillo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmobilcajatrujillo.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(
        val token: String, 
        val email: String,      // numero_documento (DNI) del cliente
        val userId: String,
        val nombres: String,
        val apellidos: String
    ) : AuthUiState()
    data class Error(val mensaje: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun login(numeroDocumento: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.login(numeroDocumento, password)
            _uiState.value = if (result.isSuccess) {
                val data = result.getOrNull()!!
                AuthUiState.Success(
                    token = data.accessToken,
                    email = data.user?.numeroDocumento ?: numeroDocumento,
                    userId = data.user?.id ?: "",
                    nombres = data.user?.nombres ?: "",
                    apellidos = data.user?.apellidos ?: ""
                )
            } else {
                AuthUiState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }
}
