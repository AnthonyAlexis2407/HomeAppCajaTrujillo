package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.data.model.Tarjeta
import com.example.appmobilcajatrujillo.ui.theme.*
import com.example.appmobilcajatrujillo.ui.viewmodel.DataUiState
import com.example.appmobilcajatrujillo.ui.viewmodel.TarjetaViewModel

@Composable
fun TarjetaScreen(
    token: String,
    navController: NavHostController,
    viewModel: TarjetaViewModel = viewModel()
) {
    val tarjetasState by viewModel.tarjetas.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        viewModel.cargarTarjetas(token)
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
                text = "Tarjetas y Créditos",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (val state = tarjetasState) {
                is DataUiState.Loading -> item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CajaRojo)
                    }
                }
                is DataUiState.Error -> item {
                    Text("Error: ${state.mensaje}", color = RojoError)
                }
                is DataUiState.Success<List<Tarjeta>> -> {
                    if (state.data.isEmpty()) {
                        item {
                            Text("No tienes tarjetas registradas", color = GrisTexto)
                        }
                    } else {
                        items(state.data) { tarjeta ->
                            TarjetaItem(tarjeta)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaItem(tarjeta: Tarjeta) {
    val gradient = if ((tarjeta.marca ?: "").lowercase() == "gold") {
        Brush.horizontalGradient(listOf(Color(0xFFB8860B), Color(0xFFDAA520)))
    } else {
        Brush.horizontalGradient(listOf(CajaAzul, CajaAzulClaro))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = (tarjeta.marca ?: "CLÁSICA").uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
                
                Text(
                    text = tarjeta.numeroEnmascarado,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("SALDO DISPONIBLE", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("S/ %,.2f".format(tarjeta.saldoDisponible), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Caja Trujillo", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
