package com.example.appmobilcajatrujillo.data.remote

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Configuración de conexión al backend FastAPI (Core Mobile — puerto 8003).
 *
 * Auto-detecta la URL correcta probando en orden:
 *  1. localhost (adb reverse activo)
 *  2. 10.0.2.2 (emulador Android Studio)
 *  3. IP del gateway WiFi (router/PC, descubierta dinámicamente)
 *  4. IPs comunes de la subred local
 *
 * Esto permite que la app funcione sin cambiar la IP al usar
 * diferentes redes WiFi (casa, universidad, oficina, etc.).
 */
object SupabaseConfig {

    private const val TAG = "SupabaseConfig"
    private const val PORT = 8003

    /** URL base ya detectada. Se inicializa con localhost como fallback. */
    @Volatile
    var BASE_URL: String = "http://127.0.0.1:$PORT/"
        private set

    /**
     * Detecta automáticamente qué host responde al backend en el puerto 8003.
     * Debe llamarse desde un hilo de background (coroutine / thread).
     *
     * @param context Contexto de Android para acceder a WifiManager
     */
    fun autoDetectBaseUrl(context: Context? = null) {
        val candidates = mutableListOf(
            "127.0.0.1",      // adb reverse (USB)
            "10.0.2.2",       // emulador Android Studio
        )

        // Intentar obtener la IP del gateway WiFi (normalmente el router)
        if (context != null) {
            val gatewayIp = getWifiGatewayIp(context)
            if (gatewayIp != null) {
                candidates.add(gatewayIp)
                Log.d(TAG, "Gateway WiFi: $gatewayIp")
            }
        }

        // Descubrir la subred del dispositivo y probar IPs comunes de PCs
        val deviceSubnet = getDeviceSubnet()
        if (deviceSubnet != null) {
            // Probar las IPs más comunes donde suele estar la PC de desarrollo
            // (sin incluir .1 que es el router, ya lo cubrimos con gateway)
            for (lastOctet in listOf(2, 3, 5, 10, 15, 20, 25, 30, 35, 40, 50, 100, 101, 102, 105, 110, 150, 200)) {
                candidates.add("$deviceSubnet.$lastOctet")
            }
        }

        // Eliminar duplicados manteniendo el orden
        val uniqueCandidates = candidates.distinct()

        for (host in uniqueCandidates) {
            val url = "http://$host:$PORT/"
            if (isPortOpen(host, PORT, 250)) {
                BASE_URL = url
                Log.i(TAG, "✅ Conexión exitosa detectada en $BASE_URL")
                return
            }
        }

        // Si ninguno responde, mantener localhost como fallback
        Log.w(TAG, "⚠️ Ningún host respondió. Usando fallback: $BASE_URL")
    }

    /**
     * Obtiene la IP del gateway WiFi usando WifiManager (la IP del router).
     * En muchos casos la PC de desarrollo está en la misma subred.
     */
    private fun getWifiGatewayIp(context: Context): String? {
        return try {
            @Suppress("DEPRECATION")
            val wifiManager = context.applicationContext
                .getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return null
            @Suppress("DEPRECATION")
            val dhcp = wifiManager.dhcpInfo ?: return null
            val gateway = dhcp.gateway
            if (gateway == 0) return null
            // Convertir int a IP (little-endian)
            "${gateway and 0xFF}.${(gateway shr 8) and 0xFF}.${(gateway shr 16) and 0xFF}.${(gateway shr 24) and 0xFF}"
        } catch (e: Exception) {
            Log.e(TAG, "Error obteniendo gateway WiFi: ${e.message}")
            null
        }
    }

    /**
     * Obtiene la subred (primeros 3 octetos) de la IP del dispositivo.
     * Ejemplo: si el dispositivo tiene 192.168.1.45, devuelve "192.168.1"
     */
    private fun getDeviceSubnet(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                // Filtrar solo interfaces WiFi/ethernet (wlan0, eth0)
                val name = iface.name.lowercase()
                if (!name.startsWith("wlan") && !name.startsWith("eth") && !name.startsWith("en")) continue

                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        val parts = ip.split(".")
                        if (parts.size == 4) {
                            return "${parts[0]}.${parts[1]}.${parts[2]}"
                        }
                    }
                }
            }
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error descubriendo subred: ${e.message}")
            null
        }
    }

    /**
     * Verifica si un puerto TCP está abierto en el host dado.
     */
    private fun isPortOpen(host: String, port: Int, timeoutMs: Int): Boolean {
        var isOpen = false
        val t = Thread {
            try {
                val socket = java.net.Socket()
                socket.connect(java.net.InetSocketAddress(host, port), timeoutMs)
                socket.close()
                isOpen = true
            } catch (_: Exception) {}
        }
        t.start()
        try {
            t.join(timeoutMs.toLong() + 100)
        } catch (_: Exception) {}
        return isOpen
    }

    const val HEADER_AUTH    = "Authorization"
    const val HEADER_CONTENT = "Content-Type"
}