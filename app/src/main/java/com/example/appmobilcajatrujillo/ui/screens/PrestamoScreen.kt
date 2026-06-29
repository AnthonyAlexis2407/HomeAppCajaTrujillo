package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.data.model.SolicitudPrestamo
import com.example.appmobilcajatrujillo.ui.theme.*
import com.example.appmobilcajatrujillo.ui.viewmodel.DataUiState
import com.example.appmobilcajatrujillo.ui.viewmodel.PrestamoViewModel
import kotlinx.coroutines.launch

@Composable
fun PrestamoScreen(
    token: String,
    userId: String,
    dni: String = "",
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
            if (viewModel.formDni.isEmpty() && dni.isNotEmpty()) {
                viewModel.formDni = dni
            }
        }
    }

    Scaffold(
        containerColor = CajaFondo,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = CajaAzul)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Solicita tu Préstamo",
                            color = CajaAzul,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Obtén el financiamiento que necesitas hoy mismo",
                            color = GrisTexto,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = viewModel.formDni,
                            onValueChange = { if(it.length <= 8) viewModel.formDni = it },
                            label = { Text("DNI del Solicitante") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Badge, null, tint = CajaAzul) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CajaRojo)
                        )
                        OutlinedTextField(
                            value = viewModel.formMonto,
                            onValueChange = { viewModel.formMonto = it },
                            label = { Text("Monto deseado") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            prefix = { Text("S/ ", fontWeight = FontWeight.Bold) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CajaRojo)
                        )
                        OutlinedTextField(
                            value = viewModel.formPlazo,
                            onValueChange = { viewModel.formPlazo = it },
                            label = { Text("Plazo (en meses)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Event, null, tint = CajaAzul) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CajaRojo)
                        )
                        OutlinedTextField(
                            value = viewModel.formIngresos,
                            onValueChange = { viewModel.formIngresos = it },
                            label = { Text("Ingresos mensuales (S/)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            prefix = { Text("S/ ", fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.Payments, null, tint = CajaAzul) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CajaRojo)
                        )
                        OutlinedTextField(
                            value = viewModel.formProposito,
                            onValueChange = { viewModel.formProposito = it },
                            label = { Text("Propósito del crédito") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2,
                            leadingIcon = { Icon(Icons.Default.Description, null, tint = CajaAzul) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CajaRojo)
                        )

                        Text("Tipo de crédito", color = CajaAzul, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Personal" to "personal", "Empresa" to "empresa", "Estudios" to "estudios").forEach { (label, value) ->
                                FilterChip(
                                    selected = viewModel.formTipo == value,
                                    onClick = { viewModel.formTipo = value },
                                    label = { Text(label, fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CajaRojo,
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
                                    scope.launch { snackbarHostState.showSnackbar("✓ Solicitud procesada correctamente") }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CajaRojo),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Text("SOLICITAR CRÉDITO", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Seguimiento de Solicitudes",
                    color = CajaAzul,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            when (val state = solicitudesState) {
                is DataUiState.Loading -> item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CajaRojo) } }
                is DataUiState.Error -> item { Text(state.mensaje, color = RojoError) }
                is DataUiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Text("No tienes solicitudes recientes", color = GrisTexto, fontSize = 13.sp, modifier = Modifier.padding(20.dp), textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        items(state.data) { solicitud ->
                            SolicitudItem(solicitud)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(30.dp)) }
        }
    }

    if (showDialog && solicitudReciente != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color.White,
            title = { Text("Resumen Enviado", color = CajaAzul, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DNI:", color = GrisTexto)
                        Text(solicitudReciente?.dni ?: "", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Monto:", color = GrisTexto)
                        Text("S/ ${solicitudReciente?.monto}", color = CajaRojo, fontWeight = FontWeight.Black)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Plazo:", color = GrisTexto)
                        Text("${solicitudReciente?.plazoMeses} meses", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tipo:", color = GrisTexto)
                        Text(solicitudReciente?.tipo ?: "", fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = GrisBorde)
                    Text("Tu solicitud está siendo evaluada. Recibirás una respuesta en un plazo máximo de 24 horas.", fontSize = 12.sp, color = GrisTexto, lineHeight = 18.sp)
                }
            },
            confirmButton = {
                Button(onClick = { showDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = CajaAzul)) {
                    Text("ENTENDIDO")
                }
            }
        )
    }
}

@Composable
fun SolicitudItem(solicitud: SolicitudPrestamo) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Crédito ${solicitud.tipo}", color = CajaAzul, fontWeight = FontWeight.Black, fontSize = 15.sp)
                Text("S/ %,.2f".format(solicitud.monto), color = NegroTexto, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Solicitado: ${solicitud.createdAt?.take(10) ?: "Hoy"}", color = GrisTexto, fontSize = 11.sp)
            }
            Surface(
                color = if (solicitud.estado.lowercase() == "pendiente") Color(0xFFFFF9C4) else VerdeExito.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = solicitud.estado.uppercase(),
                    color = if (solicitud.estado.lowercase() == "pendiente") Color(0xFFFBC02D) else VerdeExito,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
