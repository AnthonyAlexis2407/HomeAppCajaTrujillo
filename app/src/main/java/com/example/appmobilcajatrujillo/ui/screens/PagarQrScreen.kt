package com.example.appmobilcajatrujillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appmobilcajatrujillo.ui.theme.*

@Composable
fun PagarQrScreen(token: String, navController: NavHostController) {
    var showMyQr by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (showMyQr) CajaFondo else Color.Black)
    ) {
        if (!showMyQr) {
            // VISTA: ESCANEAR
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                        .padding(2.dp)
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = CajaRojo,
                        modifier = Modifier.fillMaxSize().padding(60.dp)
                    )
                }
                Spacer(Modifier.height(32.dp))
                Text(
                    "Escanea el código QR de un comercio\no de otro cliente Caja Trujillo",
                    color = Color.White,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        } else {
            // VISTA: MI QR
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Mi Código QR", color = CajaAzul, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Text("Muestra este código para recibir dinero", color = GrisTexto, fontSize = 14.sp)
                
                Spacer(Modifier.height(40.dp))
                
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(280.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCode, null, tint = CajaAzul, modifier = Modifier.size(200.dp))
                        // Logo pequeño en el centro del QR
                        Surface(color = Color.White, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("CT", color = CajaRojo, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(40.dp))
                Text("JUAN DIEGO PÉREZ", color = CajaAzul, fontWeight = FontWeight.Bold)
                Text("Cuenta Ahorros: **** 4582", color = GrisTexto, fontSize = 13.sp)
            }
        }

        // BARRA SUPERIOR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.background(if (showMyQr) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(Icons.Default.Close, null, tint = if (showMyQr) CajaAzul else Color.White)
            }
            
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Icon(Icons.Default.FlashOn, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
        
        // BOTONERA INFERIOR
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = if(showMyQr) Color.White else Color.Black.copy(alpha = 0.7f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { showMyQr = !showMyQr },
                    modifier = Modifier.weight(1f).height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if(showMyQr) CajaAzul else CajaRojo
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(if(showMyQr) Icons.Default.QrCodeScanner else Icons.Default.QrCode, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if(showMyQr) "ESCANEAR" else "MI CÓDIGO QR", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
