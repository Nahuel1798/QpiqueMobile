package com.example.qpiqueapp.ui.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.productos.ProductosResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    val listaProductos = MutableLiveData<List<Productos>>(emptyList())
    val categorias = MutableLiveData<List<Categorias>>(emptyList())
    val cargando = MutableLiveData(false)
    val total = MutableLiveData(0)
    val error = MutableLiveData<String?>(null)
    val categoriaSeleccionadaId = MutableLiveData<Int?>(null)

    private val acumulados = mutableListOf<Productos>()

    private var categoriaId: Int? = null
    private var nombre: String? = null
    private var page = 1
    private val pageSize = 12
    private var ultimaPagina = false
    private var llamadaActual: Call<ProductosResponse>? = null

    // Acciones
    fun cargarInicial() {
        llamadaActual?.cancel()
        resetear()
        cargarProductos()
    }

    fun seleccionarCategoria(nuevaCategoriaId: Int?) {
        if (categoriaId == nuevaCategoriaId && !acumulados.isEmpty()) return
        categoriaId = nuevaCategoriaId
        categoriaSeleccionadaId.value = nuevaCategoriaId
        cargarInicial()
    }

    fun buscar(texto: String?) {
        val nuevoTexto = if (texto.isNullOrBlank()) null else texto.trim()
        if (nuevoTexto == nombre && !acumulados.isEmpty()) return
        nombre = nuevoTexto
        cargarInicial()
    }

    fun cargarMas() {
        if (cargando.value == true || ultimaPagina) return
        page++
        cargarProductos()
    }

    // Privados
    private fun resetear() {
        page = 1
        ultimaPagina = false
        cargando.value = false
        acumulados.clear()
        listaProductos.value = emptyList()
    }

    fun cargarCategorias() {
        ApiClient.getInmoServicio()
            .getCategorias()
            .enqueue(object : Callback<List<Categorias>> {
                override fun onResponse(
                    call: Call<List<Categorias>>,
                    response: Response<List<Categorias>>
                ) {
                    val lista = mutableListOf<Categorias>()

                    val todas = Categorias().apply {
                        id = 0
                        nombre = "Todas"
                    }
                    lista.add(todas)

                    if (response.isSuccessful && response.body() != null) {
                        lista.addAll(response.body()!!)
                    }

                    categorias.value = lista
                }

                override fun onFailure(call: Call<List<Categorias>>, t: Throwable) {
                    categorias.value = emptyList()
                }
            })
    }

    private fun cargarProductos() {
        cargando.value = true

        val call = ApiClient.getInmoServicio().getProductos(categoriaId, nombre, page, pageSize)
        llamadaActual = call

        call.enqueue(object : Callback<ProductosResponse> {

            override fun onResponse(
                call: Call<ProductosResponse>,
                response: Response<ProductosResponse>
            ) {
                if (call.isCanceled) return
                cargando.value = false

                if (!response.isSuccessful || response.body() == null) {
                    error.value = getApplication<Application>().getString(R.string.error_respuesta)
                    return
                }
                error.value = null

                val body = response.body()!!
                val nuevos = body.productos
                total.value = body.total

                if (nuevos.isEmpty()) {
                    ultimaPagina = true
                    return
                }

                acumulados.addAll(nuevos)
                listaProductos.value = ArrayList(acumulados)
            }

            override fun onFailure(call: Call<ProductosResponse>, t: Throwable) {
                if (call.isCanceled) return
                cargando.value = false
                error.value = getApplication<Application>().getString(R.string.error_conexion)
            }
        })
    }
}
