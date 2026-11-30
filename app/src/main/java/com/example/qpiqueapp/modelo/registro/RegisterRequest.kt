package com.example.qpiqueapp.modelo.registro

data class RegisterRequest(
    var email: String? = null,
    var password: String? = null,
    var nombre: String? = null,
    var apellido: String? = null
)
