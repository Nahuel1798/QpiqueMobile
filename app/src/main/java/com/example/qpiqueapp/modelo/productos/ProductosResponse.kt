package com.example.qpiqueapp.modelo.productos

data class ProductosResponse(
    var total: Int = 0,
    var productos: List<Productos> = emptyList()
)
