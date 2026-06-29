package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.data.model.Cuenta
import com.example.appmobilcajatrujillo.data.model.Transaccion
import com.example.appmobilcajatrujillo.navigation.Screen
import com.example.appmobilcajatrujillo.ui.theme.*
import com.example.appmobilcajatrujillo.ui.viewmodel.DataUiState
import com.example.appmobilcajatrujillo.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    token: String,
    email: String,
    userId: String = "",
    nombreGlobal: String = "",
    navController: NavHostController,
    onLogout: () -> Unit,
    onMenuClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val cuentasState by viewModel.cuentas.collectAsStateWithLifecycle()
    val transaccionesState by viewModel.transacciones.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        viewModel.cargarDatos(token)
    }

    val nombreCorto = if (nombreGlobal.isNotEmpty())
        nombreGlobal.substringBefore(" ").uppercase()
    else
        email.replaceFirstChar { it.uppercase() }

    val saludo = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
        in 0..11  -> "Buenos días,"
        in 12..17 -> "Buenas tardes,"
        else      -> "Buenas noches,"
    }

    Scaffold(
        containerColor = CajaFondo,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.Notifica.createRoute(token)) },
                containerColor = CajaRojo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = "Ayuda", modifier = Modifier.size(22.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Cabecera ──────────────────────────────────────────
            item {
                HeaderSection(
                    saludo = saludo,
                    nombreCorto = nombreCorto,
                    onMenuClick = onMenuClick
                )
            }

            // ── Tarjeta de débito visual ───────────────────────
            item {
                when (val state = cuentasState) {
                    is DataUiState.Loading -> LoadingCard()
                    is DataUiState.Error   -> { /* silencioso en tarjeta */ }
                    is DataUiState.Success -> {
                        val cuenta = state.data.firstOrNull { (it.tipo ?: "").lowercase().contains("ahorros") || (it.tipo ?: "").lowercase().contains("ahorro") }
                            ?: state.data.firstOrNull()
                        if (cuenta != null) {
                            DebitCardSection(
                                cuenta = cuenta,
                                nombre = nombreGlobal.ifEmpty { email },
                                onClick = { navController.navigate(Screen.Cuenta.createRoute(token)) }
                            )
                        }
                    }
                }
            }

            // ── Accesos rápidos ────────────────────────────────
            item {
                AccesosRapidosSection(
                    onTransferirClick = { navController.navigate(Screen.Transferir.createRoute(token)) },
                    onPagarClick      = { navController.navigate(Screen.Opera.createRoute(token)) },
                    onQRClick         = { navController.navigate(Screen.PagarQR.createRoute(token)) },
                    onPrestamoClick   = { navController.navigate(Screen.Prestamo.createRoute(token)) }
                )
            }

            // ── Todos mis productos ────────────────────────────
            item { SectionTitle(title = "Mis Productos Financieros") }

            when (val state = cuentasState) {
                is DataUiState.Loading -> item { LoadingCard() }
                is DataUiState.Error   -> item { ErrorCard(mensaje = state.mensaje) }
                is DataUiState.Success -> {
                    items(state.data) { cuenta ->
                        CuentaCard(
                            cuenta  = cuenta,
                            onClick = { navController.navigate(Screen.Cuenta.createRoute(token)) }
                        )
                    }
                }
            }

            // ── Movimientos recientes ─────────────────────────
            item { SectionTitle(title = "Movimientos Recientes") }

            when (val state = transaccionesState) {
                is DataUiState.Loading -> item { LoadingCard() }
                is DataUiState.Error   -> item {
                    Text(
                        text = state.mensaje,
                        modifier = Modifier.padding(16.dp),
                        color = GrisTexto,
                        fontSize = 13.sp
                    )
                }
                is DataUiState.Success -> {
                    val ultimos = state.data.take(5)
                    if (ultimos.isEmpty()) {
                        item {
                            Text(
                                "Sin movimientos recientes",
                                modifier = Modifier.padding(20.dp),
                                color = GrisTexto,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        items(ultimos) { tx -> MovimientoRow(transaccion = tx) }
                    }
                }
            }

            // ── Banner solicitar crédito ───────────────────────
            item {
                CreditoBannerCard(onClick = { navController.navigate(Screen.Prestamo.createRoute(token)) })
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ── Header ──────────────────────────────────────────────────────
@Composable
private fun HeaderSection(saludo: String, nombreCorto: String, onMenuClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB71C1C), CajaRojo, Color(0xFFE53935))
                )
            )
            .statusBarsPadding()
            .padding(bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(saludo, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                Text(nombreCorto, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.White)
            }
        }
    }
}

// ── Tarjeta Débito Visual ───────────────────────────────────────
@Composable
private fun DebitCardSection(cuenta: Cuenta, nombre: String, onClick: () -> Unit) {
    val shimmerColors = listOf(
        Color(0xFFB71C1C),
        Color(0xFFD32F2F),
        Color(0xFFE53935),
        Color(0xFFEF5350),
        Color(0xFFD32F2F),
        Color(0xFFB71C1C)
    )
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "offset"
    )
    val brush = Brush.linearGradient(colors = shimmerColors, start = androidx.compose.ui.geometry.Offset(offset - 500f, 0f), end = androidx.compose.ui.geometry.Offset(offset, 0f))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clickable { onClick() },
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush)
                    .padding(24.dp)
            ) {
                // Círculos decorativos
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-40).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 20.dp, y = 30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f))
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "CAJA TRUJILLO",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 1.5.sp
                        )
                        Icon(Icons.Default.CreditCard, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(28.dp))
                    }

                    // Número enmascarado
                    Text(
                        text = "**** **** **** ${cuenta.numeroCuenta.takeLast(4)}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    // Bottom row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("SALDO DISPONIBLE", color = Color.White.copy(alpha = 0.75f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text(
                                "S/ %,.2f".format(cuenta.saldo),
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("TITULAR", color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp, letterSpacing = 0.5.sp)
                            Text(
                                nombre.substringBefore(" ").uppercase().take(12),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Accesos Rápidos ─────────────────────────────────────────────
@Composable
private fun AccesosRapidosSection(
    onTransferirClick: () -> Unit,
    onPagarClick: () -> Unit,
    onQRClick: () -> Unit,
    onPrestamoClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            AccesoItem(Icons.Default.SyncAlt,       "Transferir", CajaAzul,  onTransferirClick)
            AccesoItem(Icons.Default.Payment,        "Pagar",      CajaRojo,  onPagarClick)
            AccesoItem(Icons.Default.QrCodeScanner,  "Pagar QR",   Color(0xFF6A1B9A), onQRClick)
            AccesoItem(Icons.Default.RequestQuote,   "Crédito",    Color(0xFF1565C0), onPrestamoClick)
        }
    }
}

@Composable
private fun AccesoItem(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.1f),
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = NegroTexto, fontWeight = FontWeight.Medium)
    }
}

// ── Section Title ───────────────────────────────────────────────
@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        color = CajaAzul,
        fontSize = 16.sp,
        fontWeight = FontWeight.ExtraBold
    )
}

// ── Cuenta Card ─────────────────────────────────────────────────
@Composable
private fun CuentaCard(cuenta: Cuenta, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CajaAzul.copy(alpha = 0.1f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AccountBalanceWallet, null, tint = CajaAzul, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text((cuenta.tipo ?: "").uppercase(), color = GrisTexto, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Text("S/ %,.2f".format(cuenta.saldo), color = CajaAzul, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("**** ${cuenta.numeroCuenta.takeLast(4)}", color = GrisTexto, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = GrisBorde)
        }
    }
}

// ── Movimiento Row ──────────────────────────────────────────────
@Composable
private fun MovimientoRow(transaccion: Transaccion) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (transaccion.esDebito()) RojoError.copy(alpha = 0.08f) else VerdeExito.copy(alpha = 0.08f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (transaccion.esDebito()) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = if (transaccion.esDebito()) RojoError else VerdeExito,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaccion.descripcion ?: "", color = NegroTexto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(transaccion.fecha.take(10), color = GrisTexto, fontSize = 11.sp)
            }
            Text(
                text = "${if (transaccion.esDebito()) "-" else "+"}${transaccion.montoFormateado()}",
                color = if (transaccion.esDebito()) NegroTexto else VerdeExito,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(color = GrisBorde, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
    }
}

// ── Banner Crédito ──────────────────────────────────────────────
@Composable
private fun CreditoBannerCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CajaAzul)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.RequestQuote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("¿Necesitas financiamiento?", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Solicita tu crédito en minutos", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.White)
        }
    }
}

// ── Estados ─────────────────────────────────────────────────────
@Composable
private fun LoadingCard() {
    Box(
        modifier = Modifier.fillMaxWidth().height(80.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = CajaRojo, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun ErrorCard(mensaje: String) {
    Text(
        text = mensaje,
        modifier = Modifier.padding(20.dp),
        color = RojoError,
        fontSize = 13.sp
    )
}
