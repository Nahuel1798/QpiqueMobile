package com.example.qpiqueapp.modelo.venta

data class VentaActualizada(
    var detalles: List<DetalleVenta> = emptyList(),
    var clienteId: Int = 0
)
