package com.example.qpiqueapp.ui.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.productos.ProductosResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SeleccionarVPVIewModel(application: Application) : AndroidViewModel(application) {

    val productosSeleccionados = MutableLiveData<List<Productos>?>()
    val productoSeleccionado = MutableLiveData<Productos?>()
    val categorias = MutableLiveData<List<Categorias>?>()
    val cargando = MutableLiveData(false)
    val total = MutableLiveData(0)

    private val acumulados = ArrayList<Productos>()

    private var categoriaId: Int? = null
    private var nombre: String? = null
    private var page = 1
    private var pageSize = 6
    private var ultimaPagina = false

    fun seleccionarCategoria(nuevaCategoriaId: Int?) {
        categoriaId = nuevaCategoriaId
        resetear()
        cargarProductos()
    }

    fun cargarMas() {
        if (cargando.value == true || ultimaPagina) return
        page++
        cargarProductos()
    }

    fun buscar(texto: String?) {
        nombre = if (texto == null) "" else texto.trim()
        resetear()
        cargarProductos()
    }

    private fun resetear() {
        page = 1
        ultimaPagina = false
        acumulados.clear()
        productosSeleccionados.value = emptyList()
    }

    fun cargarCategorias() {
        ApiClient.getInmoServicio()
            .getCategorias()
            .enqueue(object : Callback<List<Categorias>> {
                override fun onResponse(
                    call: Call<List<Categorias>>,
                    response: Response<List<Categorias>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val lista = ArrayList<Categorias>()
                        val todas = Categorias().apply {
                            id = 0
                            nombre = "Todas"
                        }
                        lista.add(todas)
                        response.body()?.let { lista.addAll(it) }
                        categorias.value = lista
                    } else {
                        categorias.value = emptyList()
                    }
                }

                override fun onFailure(call: Call<List<Categorias>>, t: Throwable) {
                    categorias.value = emptyList()
                }
            })
    }

    fun cargarProductos() {
        ApiClient.getInmoServicio()
            .getProductos(categoriaId, nombre, page, pageSize)
            .enqueue(object : Callback<ProductosResponse> {
                override fun onResponse(
                    call: Call<ProductosResponse>,
                    response: Response<ProductosResponse>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        val nuevos = body.productos
                        total.value = body.total

                        if (nuevos == null || nuevos.isEmpty()) {
                            ultimaPagina = true
                            return
                        }
                        // Permite ver todos los productos por mas que pasemos de pagina
                        acumulados.addAll(nuevos)
                        productosSeleccionados.value = ArrayList(acumulados)
                    }
                }

                override fun onFailure(call: Call<ProductosResponse>, t: Throwable) {
                    productosSeleccionados.value = null
                    cargando.value = false
                }
            })
    }
}
