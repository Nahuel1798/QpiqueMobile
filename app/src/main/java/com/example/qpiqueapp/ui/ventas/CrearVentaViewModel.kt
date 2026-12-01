package com.example.qpiqueapp.ui.ventas

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.venta.DetalleVentaRequest
import com.example.qpiqueapp.modelo.venta.MetodoPago
import com.example.qpiqueapp.modelo.venta.VentaCrearRequest
import com.example.qpiqueapp.request.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class CrearVentaViewModel(application: Application) : AndroidViewModel(application) {

    val cargando = MutableLiveData(false)
    val ventaCreada = MutableLiveData<Boolean>()
    val error = MutableLiveData<String?>()
    private var clienteActual: Clientes? = null

    fun setCliente(cliente: Clientes) {
        clienteActual = cliente
    }

    fun getCliente(): Clientes? = clienteActual

    // Metodos
    fun crearVenta(carrito: List<Productos>?, metodoPago: String = MetodoPago.EFECTIVO) {
        if (cargando.value == true) return
        ventaCreada.value = false

        val cliente = clienteActual
        if (cliente == null || carrito.isNullOrEmpty()) {
            error.value = getApplication<Application>().getString(R.string.error_venta_incompleta)
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token.isNullOrEmpty()) {
            error.value = getApplication<Application>().getString(R.string.error_autenticacion)
            return
        }

        cargando.value = true

        // Detalle de la venta
        val detalles = ArrayList<DetalleVentaRequest>()
        for (p in carrito) {
            detalles.add(DetalleVentaRequest(p.id, p.cantidad))
        }

        val request = VentaCrearRequest(
            clienteId = cliente.id,
            metodoPago = MetodoPago.normalizar(metodoPago),
            detalles = detalles
        )

        ApiClient.getInmoServicio()
            .crearVenta("Bearer $token", request)
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    cargando.value = false

                    if (response.isSuccessful) {
                        ventaCreada.value = true
                    } else {
                        try {
                            Log.e("CrearVentaVM", response.errorBody()?.string().orEmpty())
                        } catch (e: IOException) {
                            Log.e("CrearVentaVM", "No se pudo leer el error del servidor", e)
                        }
                        error.value = getApplication<Application>().getString(
                            R.string.error_crear_venta, response.code()
                        )
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    cargando.value = false
                    Log.e("CrearVentaVM", "Error al crear la venta", t)
                    error.value = getApplication<Application>().getString(R.string.error_conexion)
                }
            })
    }

    // Resetear
    fun resetVentaCreada() {
        ventaCreada.value = false
    }
}
