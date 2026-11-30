package com.example.qpiqueapp.modelo.venta

data class DetalleVenta(
    var id: Int = 0,
    var ventaId: Int = 0,
    var productoId: Int = 0,
    var productoNombre: String? = null,
    var cantidad: Int = 0,
    var precioUnitario: Double = 0.0,
    var imagenUrl: String? = null,
    var stock: Int = 0,
    var cantidadOriginal: Int = 0
)
