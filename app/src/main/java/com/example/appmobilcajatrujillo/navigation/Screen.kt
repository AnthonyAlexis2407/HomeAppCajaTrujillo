package com.example.appmobilcajatrujillo.navigation

sealed class Screen(val route: String) {
    object Login      : Screen("login")
    object Home       : Screen("home/{token}/{email}/{userId}") {
        fun createRoute(token: String, email: String, userId: String) = "home/$token/$email/$userId"
    }
    object Cuenta     : Screen("cuenta/{token}") {
        fun createRoute(token: String) = "cuenta/$token"
    }
    object Tarjeta    : Screen("tarjeta/{token}") {
        fun createRoute(token: String) = "tarjeta/$token"
    }
    object Prestamo   : Screen("prestamo/{token}") {
        fun createRoute(token: String) = "prestamo/$token"
    }
    object Opera      : Screen("opera/{token}") {
        fun createRoute(token: String) = "opera/$token"
    }
    object Notifica   : Screen("notifica/{token}") {
        fun createRoute(token: String) = "notifica/$token"
    }
    object Contacto   : Screen("contacto")
    object Perfil     : Screen("perfil/{token}") {
        fun createRoute(token: String) = "perfil/$token"
    }
    object Comparador : Screen("comparador/{token}/{userId}") {
        fun createRoute(token: String, userId: String) = "comparador/$token/$userId"
    }
    object Transferir : Screen("transferir/{token}") {
        fun createRoute(token: String) = "transferir/$token"
    }
    object PagarQR    : Screen("pagarqr/{token}") {
        fun createRoute(token: String) = "pagarqr/$token"
    }
    object Dashboard  : Screen("dashboard/{token}") {
        fun createRoute(token: String) = "dashboard/$token"
    }
}
