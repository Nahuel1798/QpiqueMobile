package com.example.qpiqueapp.ui.ventas

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.venta.DetalleVenta
import com.example.qpiqueapp.modelo.venta.MetodoPago
import com.example.qpiqueapp.modelo.venta.VentaActualizada
import com.example.qpiqueapp.modelo.venta.VentaResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditarVentaViewModel(application: Application) : AndroidViewModel(application) {

    val ventaActualizada = MutableLiveData<VentaResponse?>()
    val error = MutableLiveData<String?>()
    val loading = MutableLiveData<Boolean>()
    val detalles = MutableLiveData<List<DetalleVenta>>(emptyList())
    private var idVenta = 0

    fun setVentaId(id: Int) {
        idVenta = id
    }

    fun getVentaId(): Int = idVenta

    // Se llama UNA sola vez al abrir una venta existente
    fun setDetalles(lista: List<DetalleVenta>) {
        detalles.value = ArrayList(lista)
    }

    // Agrega productos seleccionados
    fun agregarProductos(productos: List<Productos>) {
        val actuales = ArrayList(detalles.value ?: emptyList())

        for (p in productos) {
            var existente: DetalleVenta? = null
            for (d in actuales) {
                if (d.productoId == p.id) {
                    existente = d
                    break
                }
            }

            if (existente != null) {
                existente.cantidad = existente.cantidad + 1
            } else {
                val d = DetalleVenta().apply {
                    productoId = p.id
                    cantidad = 1
                    cantidadOriginal = 0
                    precioUnitario = p.precio
                    productoNombre = p.nombre
                    imagenUrl = p.imagenUrl
                    stock = p.stock
                }
                actuales.add(d)
            }
        }

        detalles.value = actuales
    }

    fun eliminarDetalle(detalle: DetalleVenta) {
        val lista = ArrayList(detalles.value ?: emptyList())

        lista.removeAll { d -> d.productoId == detalle.productoId }

        detalles.value = lista
    }

    // Guardar venta
    fun editarVenta(ventaId: Int, metodoPago: String = MetodoPago.EFECTIVO) {
        val lista = detalles.value

        if (lista == null || lista.isEmpty()) {
            error.value = "La venta debe tener al menos un producto"
            return
        }

        loading.value = true

        val dto = VentaActualizada().apply {
            this.metodoPago = MetodoPago.normalizar(metodoPago)
            detalles = lista
        }

        val token = ApiClient.leerToken(getApplication<Application>())

        ApiClient.getInmoServicio()
            .editarVenta("Bearer $token", ventaId, dto)
            .enqueue(object : Callback<VentaResponse> {

                override fun onResponse(call: Call<VentaResponse>, response: Response<VentaResponse>) {
                    loading.postValue(false)

                    if (response.isSuccessful && response.body() != null) {
                        ventaActualizada.postValue(response.body())
                    } else {
                        try {
                            val errorJson = response.errorBody()?.string()
                                ?: "ErrorBody null"

                            Log.e("EDITAR_VENTA_ERROR", "Código: " + response.code())
                            Log.e("EDITAR_VENTA_ERROR", "Error JSON: $errorJson")

                            error.postValue(errorJson)
                        } catch (e: Exception) {
                            Log.e("EDITAR_VENTA_ERROR", "Error leyendo errorBody", e)
                            error.postValue("Error al procesar la respuesta")
                        }
                    }
                }

                override fun onFailure(call: Call<VentaResponse>, t: Throwable) {
                    loading.postValue(false)
                    error.postValue("Error de conexión: " + t.message)
                }
            })
    }

    fun limpiar() {
        detalles.value = emptyList()
        idVenta = 0
        ventaActualizada.value = null
        error.value = null
    }
}
