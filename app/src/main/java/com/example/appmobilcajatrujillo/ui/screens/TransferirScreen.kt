package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.ui.theme.*

@Composable
fun TransferirScreen(token: String, navController: NavHostController) {
    var cuentaDestino by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var concepto by remember { mutableStateOf("") }
    var beneficiario by remember { mutableStateOf("") }

    val customTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CajaAzul,
        unfocusedBorderColor = Color.LightGray,
        focusedLabelColor = CajaAzul,
        cursorColor = CajaAzul,
        unfocusedContainerColor = Color.Transparent,
        focusedContainerColor = Color.Transparent
    )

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
                text = "Transferir Dinero",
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
            item {
                Text(
                    text = "¿A quién deseas transferir?",
                    color = CajaAzul,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = beneficiario,
                            onValueChange = { beneficiario = it },
                            label = { Text("Nombre del beneficiario") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = CajaAzul) },
                            colors = customTextFieldColors
                        )

                        OutlinedTextField(
                            value = cuentaDestino,
                            onValueChange = { cuentaDestino = it },
                            label = { Text("Número de cuenta / CCI") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.AccountBalance, null, tint = CajaAzul) },
                            colors = customTextFieldColors
                        )

                        OutlinedTextField(
                            value = monto,
                            onValueChange = { monto = it },
                            label = { Text("Monto a enviar") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            prefix = { Text("S/ ", fontWeight = FontWeight.Bold) },
                            colors = customTextFieldColors
                        )

                        OutlinedTextField(
                            value = concepto,
                            onValueChange = { concepto = it },
                            label = { Text("Concepto (Ej: Alquiler)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = customTextFieldColors
                        )

                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = { /* Lógica */ },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CajaRojo),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("CONTINUAR", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Beneficiarios frecuentes",
                    color = CajaAzul,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FrequentItem("Mamá")
                    FrequentItem("Alquiler")
                    FrequentItem("Juan P.")
                }
            }
        }
    }
}

@Composable
private fun FrequentItem(name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = CajaAzul.copy(alpha = 0.1f),
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                val initial = if (name.isNotEmpty()) "${name[0]}" else ""
                Text(
                    text = initial,
                    color = CajaAzul,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(name, fontSize = 12.sp, color = NegroTexto)
    }
}
