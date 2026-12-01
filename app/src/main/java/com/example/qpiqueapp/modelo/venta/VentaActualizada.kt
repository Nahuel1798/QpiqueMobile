package com.example.qpiqueapp.modelo.venta

data class VentaActualizada(
    var metodoPago: String = MetodoPago.EFECTIVO,
    var detalles: List<DetalleVenta> = emptyList(),
    var clienteId: Int = 0
)
