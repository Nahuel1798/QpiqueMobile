package com.example.qpiqueapp.ui.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.productos.ProductosResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EscanearCodigoViewModel(application: Application) : AndroidViewModel(application) {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _producto = MutableLiveData<Productos?>()
    val producto: LiveData<Productos?> = _producto

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var buscando = false

    fun buscarProductoPorCodigo(productoId: Int) {
        if (buscando) return
        buscando = true
        _loading.postValue(true)

        buscarEnPaginas(productoId, 1)
    }

    private fun buscarEnPaginas(productoId: Int, page: Int) {
        ApiClient.getInmoServicio().getProductos(null, null, page, 100)
            .enqueue(object : Callback<ProductosResponse> {
                override fun onResponse(
                    call: Call<ProductosResponse>,
                    response: Response<ProductosResponse>
                ) {
                    val body = response.body()
                    if (!response.isSuccessful || body == null) {
                        finalizarError(getApplication<Application>().getString(R.string.error_respuesta))
                        return
                    }

                    val encontrado = body.productos.firstOrNull { it.id == productoId }
                    if (encontrado != null) {
                        finalizarConProducto(encontrado)
                        return
                    }

                    val cargados = page * 100
                    if (body.productos.isEmpty() || cargados >= body.total) {
                        finalizarError(getApplication<Application>().getString(R.string.producto_no_encontrado_codigo))
                        return
                    }

                    buscarEnPaginas(productoId, page + 1)
                }

                override fun onFailure(call: Call<ProductosResponse>, t: Throwable) {
                    finalizarError(getApplication<Application>().getString(R.string.error_conexion))
                }
            })
    }

    private fun finalizarConProducto(producto: Productos) {
        buscando = false
        _loading.postValue(false)
        _producto.postValue(producto)
    }

    private fun finalizarError(mensaje: String) {
        buscando = false
        _loading.postValue(false)
        _error.postValue(mensaje)
    }

    fun consumirProducto() {
        _producto.value = null
    }

    fun consumirError() {
        _error.value = null
    }
}
