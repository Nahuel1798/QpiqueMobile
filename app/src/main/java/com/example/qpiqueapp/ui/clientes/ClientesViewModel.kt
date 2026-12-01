package com.example.qpiqueapp.ui.clientes

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.modelo.clientes.ClientesResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList

class ClientesViewModel(application: Application) : AndroidViewModel(application) {

    val listaClientes = MutableLiveData<List<Clientes>>()
    val cargando = MutableLiveData(false)
    val total = MutableLiveData(0)
    val error = MutableLiveData<String?>(null)

    private val acumulados = mutableListOf<Clientes>()
    private var page = 1
    private var pageSize = 12
    private var ultimaPagina = false
    private var search = ""
    private var llamadaActual: Call<ClientesResponse>? = null

    fun cargarInicial() {
        llamadaActual?.cancel()
        resetear()
        cargarClientes()
    }

    fun buscar(texto: String?) {
        val nuevoTexto = texto?.trim().orEmpty()
        if (nuevoTexto == search && !acumulados.isEmpty()) return
        search = nuevoTexto
        cargarInicial()
    }

    fun cargarMas() {
        if (cargando.value == true || ultimaPagina) return
        page++
        cargarClientes()
    }

    private fun resetear() {
        page = 1
        ultimaPagina = false
        cargando.value = false
        acumulados.clear()
        listaClientes.value = ArrayList()
    }

    fun cargarClientes() {
        if (cargando.value == true) return
        cargando.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        val authHeader = "Bearer " + token

        val call = ApiClient.getInmoServicio().getClientes(authHeader, page, pageSize, search)
        llamadaActual = call

        call.enqueue(object : Callback<ClientesResponse> {
            override fun onResponse(
                call: Call<ClientesResponse>,
                response: Response<ClientesResponse>
            ) {
                if (call.isCanceled) return
                cargando.value = false
                if (!response.isSuccessful || response.body() == null) {
                    error.value = getApplication<Application>().getString(R.string.error_respuesta)
                    return
                }
                error.value = null
                val body = response.body()!!
                val nuevos = body.clientes
                total.value = body.total
                if (nuevos.isNullOrEmpty()) {
                    ultimaPagina = true
                    return
                }
                acumulados.addAll(nuevos)
                listaClientes.value = ArrayList(acumulados)
            }

            override fun onFailure(call: Call<ClientesResponse>, t: Throwable) {
                if (call.isCanceled) return
                cargando.value = false
                Log.e("ClientesVM", "Fallo en la llamada a la API", t)
                error.value = getApplication<Application>().getString(R.string.error_conexion)
            }
        })
    }
}
