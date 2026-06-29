package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.ui.theme.*

@Composable
fun PerfilScreen(
    token: String,
    nombreGlobal: String = "",
    emailGlobal: String = "",
    apellidoGlobal: String = "",
    fechaNacimiento: String = "",
    telefono: String = "",
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    val iniciales = if (nombreGlobal.isNotEmpty()) {
        (nombreGlobal.split(" ").filter { it.isNotEmpty() }.take(1).map { it.first().uppercase() }.joinToString("") +
         apellidoGlobal.split(" ").filter { it.isNotEmpty() }.take(1).map { it.first().uppercase() }.joinToString(""))
    } else "CT"

    val displayName = buildString {
        if (nombreGlobal.isNotEmpty()) append(nombreGlobal)
        if (apellidoGlobal.isNotEmpty()) {
            if (isNotEmpty()) append(" ")
            append(apellidoGlobal)
        }
        if (isEmpty()) append("Cliente Caja Trujillo")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CajaFondo)
    ) {
        // ── Cabecera ─────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CajaRojo)
                .statusBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = Color.White)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(86.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(iniciales, color = CajaRojo, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(displayName.uppercase(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (emailGlobal.isNotEmpty()) {
                    Text("DNI: $emailGlobal", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Datos personales ─────────────────────────────────
            item { SectionHeader("DATOS PERSONALES") }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        DataRow(icon = Icons.Default.Person, label = "Nombres completos", value = displayName.ifEmpty { "—" })
                        HorizontalDivider(color = GrisBorde, thickness = 0.5.dp)
                        DataRow(icon = Icons.Default.Badge, label = "DNI", value = emailGlobal.ifEmpty { "—" })
                        if (fechaNacimiento.isNotEmpty()) {
                            HorizontalDivider(color = GrisBorde, thickness = 0.5.dp)
                            DataRow(icon = Icons.Default.CalendarMonth, label = "Fecha de nacimiento", value = fechaNacimiento)
                        }
                        if (telefono.isNotEmpty()) {
                            HorizontalDivider(color = GrisBorde, thickness = 0.5.dp)
                            DataRow(icon = Icons.Default.Phone, label = "Teléfono", value = telefono)
                        }
                    }
                }
            }

            // ── Configuración ──────────────────────────────────
            item { SectionHeader("MI CONFIGURACIÓN") }
            item { PerfilMenuItem(Icons.Default.Shield,        "Seguridad",                "Cambia tu clave y token") }
            item { PerfilMenuItem(Icons.Default.Notifications, "Preferencias",             "Notificaciones y alertas") }

            item { SectionHeader("DOCUMENTOS") }
            item { PerfilMenuItem(Icons.Default.Description,   "Estado de Cuenta",         "Descarga tus reportes") }
            item { PerfilMenuItem(Icons.Default.History,       "Historial de Operaciones", "Revisa tus movimientos") }

            // ── Cerrar sesión ─────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RojoError),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Logout, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar Sesión", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun DataRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CajaRojo.copy(alpha = 0.08f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = CajaRojo, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, color = GrisTexto, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(value, color = NegroTexto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = CajaAzul,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun PerfilMenuItem(icon: ImageVector, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = CajaAzul, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = NegroTexto, fontSize = 14.sp)
                Text(subtitle, color = GrisTexto, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = GrisBorde, modifier = Modifier.size(18.dp))
        }
    }
}
