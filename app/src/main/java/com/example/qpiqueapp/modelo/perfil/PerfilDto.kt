package com.example.qpiqueapp.modelo.perfil

import java.io.Serializable

data class PerfilDto(
    var id: String? = null,
    var nombre: String? = null,
    var apellido: String? = null,
    var email: String? = null,
    var userName: String? = null,
    var avatar: String? = null,
    var roles: List<String> = emptyList()
) : Serializable
