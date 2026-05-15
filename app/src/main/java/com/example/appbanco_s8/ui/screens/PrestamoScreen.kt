package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.SolicitudPrestamo
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import com.example.appbanco_s8.ui.viewmodel.PrestamoViewModel
import kotlinx.coroutines.launch

private val AzulMarino = Color(0xFF020B18)
private val AzulBanco  = Color(0xFF1A5DC8)
private val GrisTexto  = Color(0xFFB0B8C8)
private val GrisSurface = Color(0xFF0D1F3C)
private val VerdeExito  = Color(0xFF2ECC71)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrestamoScreen(
    token: String,
    userId: String,
    navController: NavHostController,
    viewModel: PrestamoViewModel = viewModel()
) {
    val solicitudesState by viewModel.solicitudes.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var solicitudReciente by remember { mutableStateOf<SolicitudPrestamo?>(null) }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.cargarDatos(token, userId)
        }
    }

    Scaffold(
        containerColor = AzulMarino,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Nueva Solicitud de Préstamo",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Completa los datos para tu evaluación",
                    color = GrisTexto,
                    fontSize = 13.sp
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GrisSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = viewModel.formDni,
                            onValueChange = { viewModel.formDni = it },
                            label = { Text("DNI del Solicitante") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = textFieldColors()
                        )
                        OutlinedTextField(
                            value = viewModel.formMonto,
                            onValueChange = { viewModel.formMonto = it },
                            label = { Text("Monto solicitado (S/)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = textFieldColors()
                        )
                        OutlinedTextField(
                            value = viewModel.formPlazo,
                            onValueChange = { viewModel.formPlazo = it },
                            label = { Text("Plazo en meses") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = textFieldColors()
                        )

                        // Selector de tipo (Simple)
                        Text("Tipo de Préstamo", color = GrisTexto, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Personal", "Vehicular", "Hipotecario").forEach { tipo ->
                                FilterChip(
                                    selected = viewModel.formTipo == tipo,
                                    onClick = { viewModel.formTipo = tipo },
                                    label = { Text(tipo) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AzulBanco,
                                        selectedLabelColor = Color.White,
                                        labelColor = GrisTexto
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.enviarSolicitud(token, userId) {
                                    solicitudReciente = it
                                    showDialog = true
                                    scope.launch { snackbarHostState.showSnackbar("Solicitud enviada exitosamente") }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulBanco),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("ENVIAR SOLICITUD", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Mis Solicitudes Recientes",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            when (val state = solicitudesState) {
                is DataUiState.Loading -> item { CircularProgressIndicator(color = AzulBanco) }
                is DataUiState.Error -> item { Text(state.mensaje, color = Color.Red) }
                is DataUiState.Success -> {
                    if (state.data.isEmpty()) {
                        item { Text("No tienes solicitudes pendientes", color = GrisTexto, fontSize = 13.sp) }
                    } else {
                        items(state.data) { solicitud ->
                            SolicitudItem(solicitud)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showDialog && solicitudReciente != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = GrisSurface,
            title = { Text("Resumen de Solicitud", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DNI: ${solicitudReciente?.dni}", color = GrisTexto)
                    Text("Monto: S/ ${solicitudReciente?.monto}", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Plazo: ${solicitudReciente?.plazoMeses} meses", color = GrisTexto)
                    Text("Tipo: ${solicitudReciente?.tipo}", color = GrisTexto)
                    Text("Estado: ${solicitudReciente?.estado?.uppercase()}", color = VerdeExito, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("ENTENDIDO", color = AzulBanco)
                }
            }
        )
    }
}

@Composable
fun SolicitudItem(solicitud: SolicitudPrestamo) {
    Surface(
        color = GrisSurface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AzulBanco.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(solicitud.tipo, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Monto: S/ ${solicitud.monto}", color = GrisTexto, fontSize = 12.sp)
                Text(solicitud.createdAt?.take(10) ?: "Hoy", color = GrisTexto, fontSize = 10.sp)
            }
            Surface(
                color = if (solicitud.estado == "pendiente") Color.Yellow.copy(alpha = 0.1f) else VerdeExito.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = solicitud.estado.uppercase(),
                    color = if (solicitud.estado == "pendiente") Color.Yellow else VerdeExito,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = AzulBanco,
    unfocusedBorderColor = GrisTexto.copy(alpha = 0.3f),
    focusedLabelColor = AzulBanco,
    unfocusedLabelColor = GrisTexto
)
