package com.example.qpiqueapp.modelo.login

import com.example.qpiqueapp.modelo.usuarios.User

data class LoginResponse(
    var token: String? = null,
    var user: User? = null
)
