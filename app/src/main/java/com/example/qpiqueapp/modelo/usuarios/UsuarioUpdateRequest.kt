package com.example.qpiqueapp.modelo.usuarios

import com.google.gson.annotations.SerializedName

data class UsuarioUpdateRequest(
    var id: String? = null,
    var nombre: String? = null,
    var apellido: String? = null,
    var email: String? = null,
    @field:SerializedName("Rol") var roles: String? = null,
    var avatar: String? = null
)
