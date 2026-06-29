package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.navigation.Screen
import com.example.appmobilcajatrujillo.ui.theme.*
import com.example.appmobilcajatrujillo.ui.viewmodel.DataUiState
import com.example.appmobilcajatrujillo.ui.viewmodel.HomeViewModel

/**
 * Dashboard – Resumen Financiero Personal.
 * Muestra: saldo total consolidado, resumen de ingresos vs gastos del mes,
 * distribución de productos y accesos directos a operaciones frecuentes.
 */
@Composable
fun DashboardScreen(
    token: String,
    nombreGlobal: String = "",
    navController: NavHostController,
    viewModel: HomeViewModel = viewModel()
) {
    val cuentasState by viewModel.cuentas.collectAsStateWithLifecycle()
    val transaccionesState by viewModel.transacciones.collectAsStateWithLifecycle()

    LaunchedEffect(token) { viewModel.cargarDatos(token) }

    // Calcular métricas
    val saldoTotal = when (val s = cuentasState) {
        is DataUiState.Success -> s.data.sumOf { it.saldo }
        else -> 0.0
    }
    val ingresosMes = viewModel.ingresosMes
    val gastosMes   = viewModel.gastosMes
    val ahorro      = (ingresosMes - gastosMes).coerceAtLeast(0.0)
    val pctAhorro   = if (ingresosMes > 0) (ahorro / ingresosMes).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CajaFondo),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // ── Cabecera ─────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF880E0E), CajaRojo)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Text("Resumen Financiero", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text(
                        if (nombreGlobal.isNotEmpty()) nombreGlobal.substringBefore(" ").uppercase()
                        else "MI CUENTA",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(16.dp))
                    // Saldo total
                    Text("SALDO TOTAL CONSOLIDADO", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(
                        "S/ %,.2f".format(saldoTotal),
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // ── Tarjetas de resumen mes ───────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    modifier   = Modifier.weight(1f),
                    icon       = Icons.Default.ArrowUpward,
                    iconColor  = VerdeExito,
                    label      = "Ingresos del mes",
                    value      = "S/ %,.2f".format(ingresosMes)
                )
                MetricCard(
                    modifier   = Modifier.weight(1f),
                    icon       = Icons.Default.ArrowDownward,
                    iconColor  = RojoError,
                    label      = "Gastos del mes",
                    value      = "S/ %,.2f".format(gastosMes)
                )
            }
        }

        // ── Indicador de ahorro ──────────────────────────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Tasa de Ahorro Mensual", color = GrisTexto, fontSize = 12.sp)
                            Text(
                                "S/ %,.2f".format(ahorro),
                                color = CajaAzul,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        SavingsArc(progress = pctAhorro)
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { pctAhorro },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = VerdeExito,
                        trackColor = GrisBorde
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${"%.0f".format(pctAhorro * 100)}% de tus ingresos están siendo ahorrados",
                        color = GrisTexto,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // ── Mis productos ──────────────────────────────────────
        item {
            Spacer(Modifier.height(16.dp))
            Text(
                "Mis Productos",
                modifier = Modifier.padding(horizontal = 20.dp),
                color = CajaAzul,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProductoCard(
                    modifier  = Modifier.weight(1f),
                    icon      = Icons.Default.AccountBalanceWallet,
                    label     = "Cuentas",
                    sublabel  = when (val s = cuentasState) {
                        is DataUiState.Success -> "${s.data.size} cuenta(s)"
                        else -> "Cargando..."
                    },
                    color     = CajaAzul,
                    onClick   = { navController.navigate(Screen.Cuenta.createRoute(token)) }
                )
                ProductoCard(
                    modifier  = Modifier.weight(1f),
                    icon      = Icons.Default.CreditCard,
                    label     = "Tarjetas",
                    sublabel  = "Ver mis tarjetas",
                    color     = Color(0xFF6A1B9A),
                    onClick   = { navController.navigate(Screen.Tarjeta.createRoute(token)) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProductoCard(
                    modifier  = Modifier.weight(1f),
                    icon      = Icons.Default.RequestQuote,
                    label     = "Créditos",
                    sublabel  = "Solicitar / Ver",
                    color     = Color(0xFF1565C0),
                    onClick   = { navController.navigate(Screen.Prestamo.createRoute(token)) }
                )
                ProductoCard(
                    modifier  = Modifier.weight(1f),
                    icon      = Icons.Default.Payment,
                    label     = "Pagos",
                    sublabel  = "Servicios y cuotas",
                    color     = Color(0xFF2E7D32),
                    onClick   = { navController.navigate(Screen.Opera.createRoute(token)) }
                )
            }
        }

        // ── Accesos rápidos ──────────────────────────────────────
        item {
            Spacer(Modifier.height(16.dp))
            Text(
                "Acciones Rápidas",
                modifier = Modifier.padding(horizontal = 20.dp),
                color = CajaAzul,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ActionRow(
                        icon  = Icons.Default.SyncAlt,
                        color = CajaAzul,
                        title = "Transferencia",
                        sub   = "Envía dinero a otra cuenta",
                        onClick = { navController.navigate(Screen.Transferir.createRoute(token)) }
                    )
                    HorizontalDivider(color = GrisBorde, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRow(
                        icon  = Icons.Default.QrCodeScanner,
                        color = Color(0xFF6A1B9A),
                        title = "Pagar con QR",
                        sub   = "Escanea y paga al instante",
                        onClick = { navController.navigate(Screen.PagarQR.createRoute(token)) }
                    )
                    HorizontalDivider(color = GrisBorde, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRow(
                        icon  = Icons.Default.Calculate,
                        color = CajaRojo,
                        title = "Comparar Préstamos",
                        sub   = "Simula y compara opciones",
                        onClick = { navController.navigate(Screen.Comparador.createRoute(token, "")) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier,
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.1f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = iconColor, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(label, color = GrisTexto, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(value, color = NegroTexto, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun ProductoCard(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    sublabel: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = color.copy(alpha = 0.12f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(label, color = NegroTexto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(sublabel, color = GrisTexto, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    color: Color,
    title: String,
    sub: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.1f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = NegroTexto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(sub, color = GrisTexto, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = GrisBorde, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SavingsArc(progress: Float) {
    val animProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = EaseOutCubic),
        label = "arc"
    )
    val arcColor = if (progress > 0.5f) Color(0xFF2E7D32) else Color(0xFFF9A825)

    Box(modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = GrisBorde,
                startAngle = -210f, sweepAngle = 240f,
                useCenter = false, style = stroke
            )
            drawArc(
                color = arcColor,
                startAngle = -210f, sweepAngle = 240f * animProgress,
                useCenter = false, style = stroke
            )
        }
        Text(
            text = "${"%.0f".format(animProgress * 100)}%",
            color = CajaAzul,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black
        )
    }
}
