package com.example.qpiqueapp.modelo.venta

/**
 * Métodos de pago aceptados por el backend.
 * Los valores deben coincidir exactamente con los que valida la API.
 */
object MetodoPago {
    const val EFECTIVO = "Efectivo"
    const val MERCADO_PAGO = "MercadoPago"
    const val TARJETA = "Tarjeta"

    val opciones = listOf(EFECTIVO, MERCADO_PAGO, TARJETA)

    fun normalizar(valor: String?): String {
        return when (valor?.trim()?.lowercase()) {
            "mercadopago", "mercado pago" -> MERCADO_PAGO
            "tarjeta" -> TARJETA
            "efectivo" -> EFECTIVO
            else -> EFECTIVO
        }
    }
}
