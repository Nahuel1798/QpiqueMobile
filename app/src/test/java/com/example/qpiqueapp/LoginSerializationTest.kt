package com.example.qpiqueapp

import com.example.qpiqueapp.modelo.login.LoginRequest
import com.example.qpiqueapp.modelo.login.LoginResponse
import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginSerializationTest {
    private val gson = GsonBuilder().setLenient().create()

    @Test
    fun loginRequest_usaLosCamposQueEsperaElBackend() {
        val json = gson.toJson(LoginRequest("prueba@test.com", "1234"))
        assertTrue(json.contains("\"email\""))
        assertTrue(json.contains("\"password\""))
    }

    @Test
    fun loginResponse_aceptaRolesComoString() {
        val json = """{"token":"abc","user":{"roles":"Administrador"}}"""
        val response = gson.fromJson(json, LoginResponse::class.java)
        assertEquals("abc", response.token)
        assertEquals("Administrador", response.user?.roles)
    }

    @Test
    fun loginResponse_aceptaRolesComoArreglo() {
        val json = """{"token":"abc","user":{"roles":["Administrador","Empleado"]}}"""
        val response = gson.fromJson(json, LoginResponse::class.java)
        assertEquals("Administrador, Empleado", response.user?.roles)
    }
}
