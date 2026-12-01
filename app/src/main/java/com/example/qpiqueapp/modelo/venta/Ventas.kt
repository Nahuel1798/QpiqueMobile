package com.example.qpiqueapp.modelo.venta

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Ventas(
    var id: Int = 0,
    var fecha: String? = null,
    var clienteNombre: String? = null,
    var usuarioNombre: String? = null,
    var total: Double = 0.0,
    var metodoPago: String? = null,
    @field:SerializedName("detalles") var detalleVentas: List<DetalleVenta> = emptyList()
) : Serializable
