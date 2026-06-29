package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.data.model.Pago
import com.example.appmobilcajatrujillo.ui.theme.*
import com.example.appmobilcajatrujillo.ui.viewmodel.DataUiState
import com.example.appmobilcajatrujillo.ui.viewmodel.OperaViewModel

@Composable
fun OperaScreen(
    token: String,
    navController: NavHostController,
    viewModel: OperaViewModel = viewModel()
) {
    val pagosState by viewModel.pagos.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        viewModel.cargarPagos(token)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CajaFondo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CajaRojo)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Pagos y Servicios",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Historial de Pagos", color = CajaAzul, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
            }

            when (val state = pagosState) {
                is DataUiState.Loading -> item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CajaRojo)
                    }
                }
                is DataUiState.Error -> item {
                    Text("Error: ${state.mensaje}", color = RojoError)
                }
                is DataUiState.Success -> {
                    val list = (state as DataUiState.Success<List<Pago>>).data
                    if (list.isEmpty()) {
                        item {
                            Text("No tienes pagos registrados", color = GrisTexto)
                        }
                    } else {
                        items(list) { pago ->
                            PagoItem(pago)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PagoItem(pago: Pago) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CajaAzul.copy(alpha = 0.1f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = CajaAzul)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(pago.servicio, fontWeight = FontWeight.Bold, color = NegroTexto)
                Text("Contrato: ${pago.numeroContrato}", color = GrisTexto, fontSize = 12.sp)
                Text(pago.fecha.take(10), color = GrisTexto, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "S/ %,.2f".format(pago.monto),
                    color = CajaAzul,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Text(
                    text = pago.estado.uppercase(),
                    color = if (pago.estado == "pagado") VerdeExito else RojoError,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
