package com.example.qpiqueapp.modelo.clientes

data class ClientesResponse(
    var total: Int = 0,
    var clientes: List<Clientes> = emptyList()
)
