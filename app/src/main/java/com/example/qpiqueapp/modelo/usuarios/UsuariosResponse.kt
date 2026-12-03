package com.example.qpiqueapp.modelo.usuarios

import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.google.gson.annotations.SerializedName

data class UsuariosResponse(
    @field:SerializedName("total") var total: Int = 0,
    @field:SerializedName("usuarios") var usuarios: List<PerfilDto> = emptyList()
)
