package com.example.qpiqueapp.modelo.productos

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Productos(
    var id: Int = 0,
    var nombre: String? = null,
    var descripcion: String? = null,
    var imagenUrl: String? = null,
    var precio: Double = 0.0,
    var stock: Int = 0,
    var CategoriaNombre: String? = null,
    @field:SerializedName("categoriaId") var CategoriaId: Int = 0
) : Serializable {
    var cantidad: Int = 0
}
