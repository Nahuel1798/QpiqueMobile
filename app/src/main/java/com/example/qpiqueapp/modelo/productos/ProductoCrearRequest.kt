package com.example.qpiqueapp.modelo.productos

data class ProductoCrearRequest(
    var imagen: String? = null,
    var descripcion: String? = null,
    var categoriaId: Int = 0,
    var precio: Double? = null,
    var nombre: String? = null
)
