package com.example.qpiqueapp.ui.categoria

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoriasViewModel(application: Application) : AndroidViewModel(application) {

    val listaCategorias = MutableLiveData<List<Categorias>>()
    val cargando = MutableLiveData(false)
    val categoriaSeleccionadaEditar = MutableLiveData<Categorias?>()
    val categoriaSeleccionadaEliminar = MutableLiveData<Categorias?>()
    val navegarCrearCategoria = MutableLiveData<Boolean>()
    val mensajeError = MutableLiveData<String?>()

    private var todasLasCategorias: List<Categorias> = emptyList()
    private var filtroTexto: String = ""

    fun cargarCategorias() {
        val token = ApiClient.leerToken(getApplication<Application>())
        if (token.isNullOrEmpty()) {
            mensajeError.value = "Error: token de autenticación no encontrado."
            return
        }

        cargando.value = true

        ApiClient.getInmoServicio()
            .getCategoria("Bearer $token")
            .enqueue(object : Callback<List<Categorias>> {
                override fun onResponse(
                    call: Call<List<Categorias>>,
                    response: Response<List<Categorias>>
                ) {
                    cargando.value = false
                    if (response.isSuccessful && response.body() != null) {
                        todasLasCategorias = response.body()!!
                        aplicarFiltro()
                    } else {
                        mensajeError.value = "Error al cargar categorías: respuesta no exitosa"
                    }
                }

                override fun onFailure(call: Call<List<Categorias>>, t: Throwable) {
                    cargando.value = false
                    mensajeError.value = "Error al cargar categorías: " + t.message
                }
            })
    }

    fun buscar(texto: String?) {
        filtroTexto = texto?.trim().orEmpty()
        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        if (filtroTexto.isEmpty()) {
            listaCategorias.value = todasLasCategorias
        } else {
            listaCategorias.value = todasLasCategorias.filter {
                it.nombre?.contains(filtroTexto, ignoreCase = true) == true
            }
        }
    }

    fun seleccionarEditar(categoria: Categorias) {
        categoriaSeleccionadaEditar.value = categoria
    }

    fun seleccionarEliminar(categoria: Categorias) {
        categoriaSeleccionadaEliminar.value = categoria
    }

    fun nuevoCategoria() {
        navegarCrearCategoria.value = true
    }

    fun navegarCompletado() {
        navegarCrearCategoria.value = false
        categoriaSeleccionadaEditar.value = null
        categoriaSeleccionadaEliminar.value = null
    }

    fun mensajeErrorVisto() {
        mensajeError.value = null
    }
}
