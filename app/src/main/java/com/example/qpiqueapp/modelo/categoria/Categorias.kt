package com.example.qpiqueapp.modelo.categoria

import java.io.Serializable

data class Categorias(
    var id: Int = 0,
    var nombre: String? = null,
    var estado: Boolean = false,
    var imagenUrl: String? = null
) : Serializable {
    override fun toString(): String = nombre ?: ""
}
