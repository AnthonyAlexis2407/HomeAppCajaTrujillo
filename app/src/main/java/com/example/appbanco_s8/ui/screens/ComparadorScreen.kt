package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TrendingUp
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
import com.example.appbanco_s8.data.model.ComparacionSim
import com.example.appbanco_s8.data.model.SimulationRequest
import com.example.appbanco_s8.ui.viewmodel.ComparadorViewModel
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import kotlinx.coroutines.launch

private val AzulMarino = Color(0xFF020B18)
private val AzulBanco  = Color(0xFF1A5DC8)
private val AzulClaro  = Color(0xFF1E3A6E)
private val GrisTexto  = Color(0xFFB0B8C8)
private val GrisSurface = Color(0xFF0D1F3C)

@Composable
fun ComparadorScreen(
    token: String,
    userId: String,
    navController: NavHostController,
    viewModel: ComparadorViewModel = viewModel()
) {
    val historialState by viewModel.historial.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.cargarHistorial(token, userId)
        }
    }

    val sim1 by remember { derivedStateOf { viewModel.getSimulation(viewModel.sim1Monto, viewModel.sim1Plazo) } }
    val sim2 by remember { derivedStateOf { viewModel.getSimulation(viewModel.sim2Monto, viewModel.sim2Plazo) } }
    val sim3 by remember { derivedStateOf { viewModel.getSimulation(viewModel.sim3Monto, viewModel.sim3Plazo) } }

    Scaffold(
        containerColor = AzulMarino,
        snackbarHost = { 
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = AzulBanco,
                    contentColor = Color.White,
                    snackbarData = data
                )
            }
        }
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Comparador de Préstamos",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Simulaciones personalizadas (TEM 3%)",
                            color = GrisTexto,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            viewModel.sim1Monto = ""; viewModel.sim1Plazo = ""
                            viewModel.sim2Monto = ""; viewModel.sim2Plazo = ""
                            viewModel.sim3Monto = ""; viewModel.sim3Plazo = ""
                        }
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Limpiar", tint = Color.Red.copy(alpha = 0.7f))
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GrisSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SimulationInputColumn("Opción A", viewModel.sim1Monto, { viewModel.sim1Monto = it }, viewModel.sim1Plazo, { viewModel.sim1Plazo = it }, Modifier.weight(1f))
                        SimulationInputColumn("Opción B", viewModel.sim2Monto, { viewModel.sim2Monto = it }, viewModel.sim2Plazo, { viewModel.sim2Plazo = it }, Modifier.weight(1f))
                        SimulationInputColumn("Opción C", viewModel.sim3Monto, { viewModel.sim3Monto = it }, viewModel.sim3Plazo, { viewModel.sim3Plazo = it }, Modifier.weight(1f))
                    }
                }
            }

            item {
                ComparisonTable(sim1, sim2, sim3)
            }

            item {
                Button(
                    onClick = {
                        if (sim1.monto == 0.0 && sim2.monto == 0.0 && sim3.monto == 0.0) {
                            scope.launch { snackbarHostState.showSnackbar("Ingresa al menos un monto para comparar") }
                        } else {
                            viewModel.guardarComparacion(token, userId) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("✓ Comparación guardada en tu historial")
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulBanco),
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("GUARDAR COMPARACIÓN", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = AzulClaro.copy(alpha = 0.3f), thickness = 1.dp)
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = AzulBanco, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ÚLTIMOS REGISTROS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }

            when (val state = historialState) {
                is DataUiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AzulBanco, strokeWidth = 3.dp)
                    }
                }
                is DataUiState.Error -> item { 
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(state.mensaje, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                    }
                }
                is DataUiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = GrisTexto.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("Aún no tienes simulaciones guardadas", color = GrisTexto, fontSize = 13.sp)
                            }
                        }
                    } else {
                        items(state.data) { comp ->
                            HistorialItem(comp)
                        }
                    }
                }
            }
            
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun SimulationInputColumn(
    label: String,
    monto: String,
    onMontoChange: (String) -> Unit,
    plazo: String,
    onPlazoChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = monto,
            onValueChange = onMontoChange,
            label = { Text("Monto", fontSize = 10.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = AzulBanco,
                unfocusedBorderColor = GrisSurface
            )
        )
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = plazo,
            onValueChange = onPlazoChange,
            label = { Text("Meses", fontSize = 10.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = AzulBanco,
                unfocusedBorderColor = GrisSurface
            )
        )
    }
}

@Composable
fun ComparisonTable(sim1: SimulationRequest, sim2: SimulationRequest, sim3: SimulationRequest) {
    Surface(
        color = GrisSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            TableRow("Cuota Mens.", sim1.cuota, sim2.cuota, sim3.cuota)
            HorizontalDivider(color = AzulMarino, modifier = Modifier.padding(vertical = 8.dp))
            TableRow("Total Interés", sim1.totalIntereses, sim2.totalIntereses, sim3.totalIntereses)
            HorizontalDivider(color = AzulMarino, modifier = Modifier.padding(vertical = 8.dp))
            TableRow("Total a Pagar", sim1.totalPagar, sim2.totalPagar, sim3.totalPagar)
        }
    }
}

@Composable
fun TableRow(label: String, val1: Double, val2: Double, val3: Double) {
    Column {
        Text(label, color = GrisTexto, fontSize = 12.sp)
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = "S/ %.2f".format(val1), color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(text = "S/ %.2f".format(val2), color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(text = "S/ %.2f".format(val3), color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun HistorialItem(comp: ComparacionSim) {
    Surface(
        color = GrisSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AzulClaro.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(AzulBanco, CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Simulación Bancaria",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = comp.fecha?.take(16)?.replace("T", " ") ?: "Reciente",
                    color = GrisTexto,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (comp.sim1 != null && comp.sim1.monto > 0) MiniSim(comp.sim1, "Opción A", Modifier.weight(1f))
                if (comp.sim2 != null && comp.sim2.monto > 0) MiniSim(comp.sim2, "Opción B", Modifier.weight(1f))
                if (comp.sim3 != null && comp.sim3.monto > 0) MiniSim(comp.sim3, "Opción C", Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MiniSim(sim: SimulationRequest, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(AzulMarino.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(label, color = AzulBanco, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp)
        Spacer(Modifier.height(6.dp))
        Text("MONTO", color = GrisTexto.copy(alpha = 0.7f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text("S/ %,.0f".format(sim.monto), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("CUOTA", color = GrisTexto.copy(alpha = 0.7f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text("S/ %,.2f".format(sim.cuota), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
