package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.ui.theme.*

data class Notificacion(val icon: androidx.compose.ui.graphics.vector.ImageVector, val title: String, val body: String, val time: String, val isRead: Boolean)

@Composable
fun NotificaScreen(token: String, navController: NavHostController) {
    val mockNotis = listOf(
        Notificacion(Icons.Default.Lock, "Ingreso Exitoso", "Se ha detectado un inicio de sesión en un dispositivo nuevo.", "Hace 10 min", false),
        Notificacion(Icons.Default.RequestQuote, "¡Préstamo Disponible!", "Tienes una campaña de S/ 5,000 lista para ti.", "Hace 2 horas", false),
        Notificacion(Icons.Default.CheckCircle, "Pago Confirmado", "Tu recibo de Luz del Sur por S/ 120.50 ha sido pagado.", "Ayer", true),
        Notificacion(Icons.Default.CreditCard, "Compra con Tarjeta", "Consumo en Supermercados Metro por S/ 85.00.", "Ayer", true)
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
            Text("Notificaciones", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(mockNotis) { noti ->
                NotiItem(noti)
                HorizontalDivider(color = GrisBorde, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun NotiItem(noti: Notificacion) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (noti.isRead) Color.White else CajaAzul.copy(alpha = 0.03f))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = if (noti.isRead) GrisBorde.copy(alpha = 0.3f) else CajaRojo.copy(alpha = 0.1f),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(noti.icon, null, tint = if (noti.isRead) Color.Gray else CajaRojo, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(noti.title, fontWeight = if (noti.isRead) FontWeight.Bold else FontWeight.Black, color = CajaAzul, fontSize = 15.sp)
            Text(noti.body, color = NegroTexto, fontSize = 13.sp, lineHeight = 18.sp)
            Text(noti.time, color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        if (!noti.isRead) {
            Box(modifier = Modifier.size(8.dp).background(CajaRojo, CircleShape))
        }
    }
}
