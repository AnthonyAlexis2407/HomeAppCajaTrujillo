package com.example.appmobilcajatrujillo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.appmobilcajatrujillo.navigation.Screen
import com.example.appmobilcajatrujillo.ui.theme.*
import kotlinx.coroutines.launch

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

data class DrawerItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    token: String,
    email: String,
    userId: String = "",
    nombreGlobal: String = "",
    navController: NavHostController,
    onLogout: () -> Unit,
    onOpenDrawer: ((openFn: () -> Unit) -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope       = rememberCoroutineScope()

    SideEffect {
        onOpenDrawer?.invoke {
            scope.launch { drawerState.open() }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("/") ?: ""

    val nombreCorto = if (nombreGlobal.isNotEmpty()) nombreGlobal.substringBefore(" ").uppercase() else email.substringBefore("@").replaceFirstChar { it.uppercase() }
    val iniciales   = nombreCorto.take(2).uppercase()

    val bottomItems = listOf(
        BottomNavItem("Inicio",    Icons.Filled.Home,                  Screen.Home.route.substringBefore("/")),
        BottomNavItem("Cuentas",   Icons.Filled.AccountBalanceWallet,  Screen.Cuenta.route.substringBefore("/")),
        BottomNavItem("Dashboard", Icons.Filled.BarChart,              Screen.Dashboard.route.substringBefore("/")),
        BottomNavItem("Créditos",  Icons.Filled.CreditCard,           Screen.Prestamo.route.substringBefore("/")),
        BottomNavItem("Perfil",    Icons.Filled.Person,               Screen.Perfil.route.substringBefore("/"))
    )

    val drawerItems = listOf(
        DrawerItem("Resumen Financiero",       Icons.Outlined.BarChart, {
            navController.navigate(Screen.Dashboard.createRoute(token))
        }),
        DrawerItem("Comparador de préstamos", Icons.Outlined.Calculate, {
            navController.navigate(Screen.Comparador.createRoute(token, userId))
        }),
        DrawerItem("Solicitar préstamo",      Icons.Outlined.RequestQuote, {
            navController.navigate(Screen.Prestamo.createRoute(token))
        }),
        DrawerItem("Transferir",              Icons.Outlined.SyncAlt, {
            navController.navigate(Screen.Transferir.createRoute(token))
        }),
        DrawerItem("Pagos de Servicios",      Icons.Outlined.Payment, {
            navController.navigate(Screen.Opera.createRoute(token))
        }),
        DrawerItem("Notificaciones",          Icons.Outlined.Notifications, {
            navController.navigate(Screen.Notifica.createRoute(token))
        }),
        DrawerItem("Cuentas y Tarjetas",      Icons.Outlined.CreditCard, {
            navController.navigate(Screen.Tarjeta.createRoute(token))
        }),
        DrawerItem("Ayuda",                   Icons.Outlined.HelpOutline,    {}),
        DrawerItem("Salir",                   Icons.Outlined.Logout,         onLogout, isDestructive = true)
    )

    ModalNavigationDrawer(
        drawerState   = drawerState,
        drawerContent = {
            DrawerContent(
                nombreCorto = nombreCorto,
                iniciales   = iniciales,
                items       = drawerItems,
                onClose     = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            containerColor = CajaFondo,
            bottomBar = {
                BottomNavBar(
                    items        = bottomItems,
                    currentRoute = currentRoute,
                    onItemClick  = { item ->
                        val route = when (item.label) {
                            "Inicio"    -> Screen.Home.createRoute(token, email, userId)
                            "Cuentas"   -> Screen.Cuenta.createRoute(token)
                            "Dashboard" -> Screen.Dashboard.createRoute(token)
                            "Créditos"  -> Screen.Prestamo.createRoute(token)
                            "Perfil"    -> Screen.Perfil.createRoute(token)
                            else        -> null
                        }
                        route?.let {
                            navController.navigate(it) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        }
                    }
                )
            }
        ) { paddingValues ->
            content(paddingValues)
        }
    }
}

@Composable
private fun BottomNavBar(
    items: List<BottomNavItem>,
    currentRoute: String,
    onItemClick: (BottomNavItem) -> Unit
) {
    Column {
        HorizontalDivider(color = GrisBorde, thickness = 0.5.dp)
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 0.dp
        ) {
            items.forEach { item ->
                val selected = currentRoute.startsWith(item.route)
                NavigationBarItem(
                    selected = selected,
                    onClick  = { onItemClick(item) },
                    icon = { 
                        Icon(
                            imageVector = item.icon, 
                            contentDescription = item.label, 
                            modifier = Modifier.size(26.dp) 
                        ) 
                    },
                    label  = { 
                        Text(
                            text = item.label, 
                            fontSize = 11.sp, 
                            fontWeight = if(selected) FontWeight.Bold else FontWeight.Medium
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor   = CajaRojo,
                        selectedTextColor   = CajaRojo,
                        unselectedIconColor = GrisTexto,
                        unselectedTextColor = GrisTexto,
                        indicatorColor      = CajaRojo.copy(alpha = 0.08f)
                    )
                )
            }
        }
    }
}

@Composable
private fun DrawerContent(
    nombreCorto: String,
    iniciales: String,
    items: List<DrawerItem>,
    onClose: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        modifier             = Modifier.width(300.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CajaRojo)
                .padding(24.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = iniciales, color = CajaRojo, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(16.dp))
                Text(text = nombreCorto, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "Cliente Caja Trujillo", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        items.forEach { item ->
            NavigationDrawerItem(
                label = { Text(item.label, fontWeight = if(item.isDestructive) FontWeight.Bold else FontWeight.Normal) },
                selected = false,
                onClick = {
                    item.onClick()
                    if (!item.isDestructive) onClose()
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = if (item.isDestructive) RojoError else CajaAzul
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = Color.Transparent,
                    unselectedTextColor = if(item.isDestructive) RojoError else NegroTexto
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }
    }
}
