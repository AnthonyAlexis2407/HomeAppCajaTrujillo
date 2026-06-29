package com.example.appmobilcajatrujillo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Cuenta de ahorro del cliente.
 * Coincide con CuentaAhorroOut del backend:
 * { id, cod_cuenta_ahorro, tipo_cuenta, moneda, saldo_capital, saldo_interes, tea, estado }
 */
data class Cuenta(
    val id: String = "",
    @SerializedName("cod_cuenta_ahorro")
    val numeroCuenta: String = "",
    @SerializedName("tipo_cuenta")
    val tipo: String? = "",
    val moneda: String? = "PEN",
    @SerializedName("saldo_capital")
    val saldo: Double = 0.0,
    @SerializedName("saldo_interes")
    val saldoInteres: Double? = 0.0,
    val tea: Double? = 0.0,
    val estado: String? = ""
)

/**
 * Movimiento/transacción del cliente.
 * Coincide con MovimientoOut del backend:
 * { id, cod_operacion, cod_cuenta, tipo, concepto, canal, monto, moneda, fecha_operacion }
 */
data class Transaccion(
    val id: String = "",
    @SerializedName("cod_operacion")
    val codOperacion: String = "",
    @SerializedName("cod_cuenta")
    val codCuenta: String? = "",
    val tipo: String? = "",        // DEB / CRE / TRF
    @SerializedName("concepto")
    val descripcion: String? = "",
    val canal: String? = "",       // APP / WEB / CAJA
    val monto: Double = 0.0,
    val moneda: String? = "PEN",
    @SerializedName("fecha_operacion")
    val fecha: String = ""
) {
    fun esDebito() = tipo == "DEB" || tipo == "debito"
    fun montoFormateado() = "S/ %,.2f".format(monto)
}

/**
 * Cuenta de ahorro para la pantalla de ahorro (misma estructura que Cuenta).
 */
data class CuentaAhorro(
    val id: String = "",
    @SerializedName("cod_cuenta_ahorro")
    val numeroCuenta: String = "",
    @SerializedName("saldo_capital")
    val saldo: Double = 0.0,
    @SerializedName("saldo_interes")
    val saldoInteres: Double? = 0.0,
    val tea: Double? = 0.0,
    val estado: String? = ""
) {
    /** Porcentaje de ahorro vs una meta fija de S/ 10,000 */
    fun porcentaje() = (saldo / 10000.0).coerceIn(0.0, 1.0).toFloat()
}