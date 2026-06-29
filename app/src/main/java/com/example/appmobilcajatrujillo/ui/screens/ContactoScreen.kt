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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.ui.theme.*

@Composable
fun ContactoScreen(navController: NavHostController) {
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
                text = "Centro de Ayuda",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("¿Cómo podemos ayudarte hoy?", color = CajaAzul, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            }

            item {
                ContactCard(
                    icon = Icons.Default.Phone,
                    title = "Banca por Teléfono",
                    desc = "(044) 471000",
                    color = CajaAzul
                )
            }

            item {
                ContactCard(
                    icon = Icons.Default.Chat,
                    title = "WhatsApp Corporativo",
                    desc = "987 654 321",
                    color = VerdeExito
                )
            }

            item {
                ContactCard(
                    icon = Icons.Default.LocationOn,
                    title = "Agencias y Cajeros",
                    desc = "Encuentra la oficina más cercana",
                    color = CajaRojo
                )
            }

            item {
                ContactCard(
                    icon = Icons.Default.Help,
                    title = "Preguntas Frecuentes",
                    desc = "Resuelve tus dudas al instante",
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun ContactCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.1f),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = color)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = NegroTexto, fontSize = 16.sp)
                Text(desc, color = CajaAzul, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
