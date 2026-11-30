package com.example.qpiqueapp.modelo.clientes

data class ClientesCrearRequest(
    var nombre: String? = null,
    var apellido: String? = null,
    var telefono: String? = null,
    var email: String? = null
)
