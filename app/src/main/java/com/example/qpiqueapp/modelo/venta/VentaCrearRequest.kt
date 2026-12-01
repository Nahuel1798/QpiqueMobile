package com.example.qpiqueapp.modelo.venta

data class VentaCrearRequest(
    var clienteId: Int = 0,
    var metodoPago: String = MetodoPago.EFECTIVO,
    var detalles: List<DetalleVentaRequest> = emptyList()
)
