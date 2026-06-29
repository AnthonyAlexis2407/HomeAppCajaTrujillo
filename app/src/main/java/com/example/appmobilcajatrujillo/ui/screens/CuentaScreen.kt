package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.data.model.Cuenta
import com.example.appmobilcajatrujillo.ui.theme.*
import com.example.appmobilcajatrujillo.ui.viewmodel.CuentaViewModel
import com.example.appmobilcajatrujillo.ui.viewmodel.DataUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuentaScreen(
    token: String,
    navController: NavHostController,
    viewModel: CuentaViewModel = viewModel()
) {
    val cuentasState by viewModel.cuentas.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        viewModel.cargarCuentas(token)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Cuentas", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = CajaRojo)
            )
        },
        containerColor = CajaFondo
    ) { padding ->
        when (val state = cuentasState) {
            is DataUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CajaRojo)
                }
            }
            is DataUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(state.mensaje, color = RojoError, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            is DataUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data) { cuenta ->
                        CuentaItem(cuenta)
                    }
                }
            }
        }
    }
}

@Composable
private fun CuentaItem(cuenta: Cuenta) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text((cuenta.tipo ?: "").uppercase(), color = GrisTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("S/ %,.2f".format(cuenta.saldo), color = CajaAzul, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(cuenta.numeroCuenta, color = GrisTexto, fontSize = 14.sp)
        }
    }
}
