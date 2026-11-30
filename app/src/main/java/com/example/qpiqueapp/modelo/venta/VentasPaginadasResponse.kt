package com.example.qpiqueapp.modelo.venta

data class VentasPaginadasResponse(
    var ventas: List<Ventas> = emptyList(),
    var total: Int = 0,
    var page: Int = 0,
    var currentPage: Int = 0
) {
    // El backend devuelve "total", pero la UI lo consumía como totalPages.
    var totalPages: Int
        get() = total
        set(value) {
            total = value
        }
}
