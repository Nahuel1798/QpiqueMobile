package com.example.qpiqueapp.modelo.clientes

import java.io.Serializable

data class Clientes(
    var id: Int = 0,
    var nombre: String? = null,
    var apellido: String? = null,
    var telefono: String? = null,
    var email: String? = null
) : Serializable
