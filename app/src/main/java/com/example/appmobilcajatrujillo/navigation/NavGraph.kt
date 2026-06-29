package com.example.appmobilcajatrujillo.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.appmobilcajatrujillo.ui.components.AppScaffold
import com.example.appmobilcajatrujillo.ui.screens.*

@Composable
fun AppNavGraph(navController: NavHostController) {

    var tokenGlobal       by remember { mutableStateOf("") }
    var emailGlobal       by remember { mutableStateOf("") }
    var userIdGlobal      by remember { mutableStateOf("") }
    var nombreGlobal      by remember { mutableStateOf("") }
    var apellidoGlobal    by remember { mutableStateOf("") }

    val doLogout: () -> Unit = {
        tokenGlobal    = ""
        emailGlobal    = ""
        userIdGlobal   = ""
        nombreGlobal   = ""
        apellidoGlobal = ""
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController    = navController,
        startDestination = Screen.Login.route
    ) {

        // ── Login ───────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { token, email, userId, nombres, apellidos ->
                    tokenGlobal    = token
                    emailGlobal    = email
                    userIdGlobal   = userId
                    nombreGlobal   = nombres
                    apellidoGlobal = apellidos
                    navController.navigate(Screen.Home.createRoute(token, email, userId)) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Home ────────────────────────────────────────────────
        composable(
            route     = Screen.Home.route,
            arguments = listOf(
                navArgument("token")  { type = NavType.StringType },
                navArgument("email")  { type = NavType.StringType },
                navArgument("userId") { type = NavType.StringType }
            )
        ) { back ->
            val token  = back.arguments?.getString("token")  ?: tokenGlobal
            val email  = back.arguments?.getString("email")  ?: emailGlobal
            val userId = back.arguments?.getString("userId") ?: userIdGlobal

            if (token.isNotEmpty()) {
                tokenGlobal  = token
                emailGlobal  = email
                userIdGlobal = userId
            }

            var openDrawer by remember { mutableStateOf<(() -> Unit)?>(null) }

            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout,
                onOpenDrawer  = { fn -> openDrawer = fn }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    HomeScreen(
                        token         = tokenGlobal,
                        email         = emailGlobal,
                        nombreGlobal  = nombreGlobal,
                        navController = navController,
                        onLogout      = doLogout,
                        onMenuClick   = { openDrawer?.invoke() }
                    )
                }
            }
        }

        // ── Cuenta ──────────────────────────────────────────────
        composable(
            route     = Screen.Cuenta.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    CuentaScreen(token = token, navController = navController)
                }
            }
        }

        // ── Tarjeta ─────────────────────────────────────────────
        composable(
            route     = Screen.Tarjeta.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    TarjetaScreen(token = token, navController = navController)
                }
            }
        }

        // ── Préstamo ─────────────────────────────────────────────
        composable(
            route     = Screen.Prestamo.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token  = back.arguments?.getString("token") ?: tokenGlobal
            val userId = userIdGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    PrestamoScreen(token = token, userId = userId, dni = emailGlobal, navController = navController)
                }
            }
        }

        // ── Opera ────────────────────────────────────────────────
        composable(
            route     = Screen.Opera.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    OperaScreen(token = token, navController = navController)
                }
            }
        }

        // ── Notificaciones ───────────────────────────────────────
        composable(
            route     = Screen.Notifica.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    NotificaScreen(token = token, navController = navController)
                }
            }
        }

        // ── Contacto ─────────────────────────────────────────────
        composable(Screen.Contacto.route) {
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    ContactoScreen(navController = navController)
                }
            }
        }

        // ── Perfil ───────────────────────────────────────────────
        composable(
            route     = Screen.Perfil.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            // PerfilScreen no usa AppScaffold para mostrar la cabecera completa con foto
            PerfilScreen(
                token         = token,
                nombreGlobal  = nombreGlobal,
                emailGlobal   = emailGlobal,
                apellidoGlobal = apellidoGlobal,
                navController = navController,
                onLogout      = doLogout
            )
        }

        // ── Dashboard (Resumen Financiero) ───────────────────────
        composable(
            route     = Screen.Dashboard.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    DashboardScreen(
                        token         = token,
                        nombreGlobal  = nombreGlobal,
                        navController = navController
                    )
                }
            }
        }

        // ── Comparador ───────────────────────────────────────────
        composable(
            route     = Screen.Comparador.route,
            arguments = listOf(
                navArgument("token")  { type = NavType.StringType },
                navArgument("userId") { type = NavType.StringType }
            )
        ) { back ->
            val token  = back.arguments?.getString("token")  ?: tokenGlobal
            val userId = back.arguments?.getString("userId") ?: userIdGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    ComparadorScreen(token = token, userId = userId, navController = navController)
                }
            }
        }

        // ── Transferir ───────────────────────────────────────────
        composable(
            route     = Screen.Transferir.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    TransferirScreen(token = token, navController = navController)
                }
            }
        }

        // ── Pagar QR ─────────────────────────────────────────────
        composable(
            route     = Screen.PagarQR.route,
            arguments = listOf(navArgument("token") { type = NavType.StringType })
        ) { back ->
            val token = back.arguments?.getString("token") ?: tokenGlobal
            AppScaffold(
                token         = tokenGlobal,
                email         = emailGlobal,
                userId        = userIdGlobal,
                nombreGlobal  = nombreGlobal,
                navController = navController,
                onLogout      = doLogout
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    PagarQrScreen(token = token, navController = navController)
                }
            }
        }
    }
}
