package com.example.qpiqueapp.modelo.venta

data class VentaCrearRequest(
    var clienteId: Int = 0,
    var detalles: List<DetalleVentaRequest> = emptyList()
)
