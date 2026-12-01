package com.example.qpiqueapp.ui.inicio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.productos.ProductosResponse
import com.example.qpiqueapp.modelo.venta.Ventas
import com.example.qpiqueapp.modelo.venta.VentasPaginadasResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InicioViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        /** Debajo de este stock el producto aparece en "Stock para reponer". */
        const val UMBRAL_STOCK = 5
        private const val MAX_ALERTAS = 6
        private const val PAGE_SIZE = 100
    }

    val ventasHoy = MutableLiveData<List<Ventas>>(emptyList())
    val stockBajo = MutableLiveData<List<Productos>>(emptyList())
    val alertasStock = MutableLiveData(0)
    val cargando = MutableLiveData(false)
    val error = MutableLiveData<String?>(null)

    private var cargado = false
    private var pendientes = 0

    fun cargar(forzar: Boolean = false) {
        if (cargado && !forzar) return
        cargado = true
        pendientes = 2
        cargando.value = true
        error.value = null

        val token = "Bearer " + ApiClient.leerToken(getApplication())
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        ApiClient.getInmoServicio()
            .getVentas(token, null, null, null, hoy, null, null, 1, PAGE_SIZE)
            .enqueue(object : Callback<VentasPaginadasResponse> {
                override fun onResponse(
                    call: Call<VentasPaginadasResponse>,
                    response: Response<VentasPaginadasResponse>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        ventasHoy.value = body.ventas.orEmpty()
                    } else {
                        error.value = getApplication<Application>()
                            .getString(R.string.error_respuesta)
                    }
                    finalizar()
                }

                override fun onFailure(
                    call: Call<VentasPaginadasResponse>,
                    t: Throwable
                ) {
                    error.value = getApplication<Application>()
                        .getString(R.string.error_conexion)
                    finalizar()
                }
            })

        ApiClient.getInmoServicio()
            .getProductos(null, null, 1, PAGE_SIZE)
            .enqueue(object : Callback<ProductosResponse> {
                override fun onResponse(
                    call: Call<ProductosResponse>,
                    response: Response<ProductosResponse>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        val bajos = body.productos
                            .filter { it.stock <= UMBRAL_STOCK }
                            .sortedWith(compareBy({ it.stock }, { it.nombre.orEmpty() }))

                        alertasStock.value = bajos.size
                        stockBajo.value = bajos.take(MAX_ALERTAS)
                    } else {
                        error.value = getApplication<Application>()
                            .getString(R.string.error_respuesta)
                    }
                    finalizar()
                }

                override fun onFailure(
                    call: Call<ProductosResponse>,
                    t: Throwable
                ) {
                    error.value = getApplication<Application>()
                        .getString(R.string.error_conexion)
                    finalizar()
                }
            })
    }

    private fun finalizar() {
        pendientes -= 1
        if (pendientes <= 0) {
            pendientes = 0
            cargando.value = false
        }
    }
}
