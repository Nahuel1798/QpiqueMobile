package com.example.qpiqueapp.ui.ventas

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.modelo.usuarios.User
import com.example.qpiqueapp.modelo.venta.Ventas
import com.example.qpiqueapp.modelo.venta.VentasPaginadasResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VentasViewModel(application: Application) : AndroidViewModel(application) {

    val ventas = MutableLiveData<List<Ventas>>(emptyList())
    private val ventasAcumuladas = ArrayList<Ventas>()

    val clienteSeleccionado = MutableLiveData<Clientes?>()
    private val usuarioSeleccionado = MutableLiveData<User?>()

    val filtroFecha = MutableLiveData<String?>()
    private val filtroTexto = MutableLiveData<String?>()

    val cargandoLiveData = MutableLiveData(false)
    val error = MutableLiveData<String?>(null)

    private var currentPage = 1
    private val pageSize = 10
    private var cargando = false
    private var ultimaPagina = false
    private var requestId = 0

    fun isLoading(): Boolean = cargando

    fun isLastPage(): Boolean = ultimaPagina

    // Cliente
    fun setClienteSeleccionado(cliente: Clientes) {
        clienteSeleccionado.value = cliente
    }

    fun deseleccionarCliente() {
        clienteSeleccionado.value = null
    }

    // Filtros
    fun setFechaFiltro(fecha: String) {
        filtroFecha.value = fecha
        reiniciarCarga()
    }

    fun buscar(texto: String?) {
        filtroTexto.value = if (texto == null || texto.trim().isEmpty()) null else texto.trim()
        reiniciarCarga()
    }

    fun limpiarFechaFiltro() {
        filtroFecha.value = null
        reiniciarCarga()
    }

    fun recargar() {
        reiniciarCarga()
    }

    private fun reiniciarCarga() {
        currentPage = 1
        ultimaPagina = false
        cargando = false
        requestId++

        error.value = null
        ventasAcumuladas.clear()
        ventas.value = emptyList()

        cargarVentas()
    }

    fun cargarVentas() {
        if (cargando || ultimaPagina) return
        cargando = true
        cargandoLiveData.value = true
        val id = requestId

        val token = "Bearer " + ApiClient.leerToken(getApplication<Application>())

        val dia = filtroFecha.value
        Log.d("VentasVM", "Enviando dia: $dia")
        val texto = filtroTexto.value
        val clienteObj = clienteSeleccionado.value
        val cliente = clienteObj?.id?.toString()
        val usuarioObj = usuarioSeleccionado.value
        val usuario = usuarioObj?.id

        Log.d("VentasVM", "Enviando dia: $dia")

        ApiClient.getInmoServicio()
            .getVentas(
                token,
                cliente,      // cliente
                usuario,      // usuario
                texto,        // producto
                dia,          // dia (fecha)
                null,         // fechaDesde
                null,         // fechaHasta
                currentPage,
                pageSize
            )
            .enqueue(object : Callback<VentasPaginadasResponse> {
                override fun onResponse(
                    call: Call<VentasPaginadasResponse>,
                    response: Response<VentasPaginadasResponse>
                ) {
                    if (id != requestId) return
                    cargando = false
                    cargandoLiveData.value = false

                    val body = response.body()
                    if (!response.isSuccessful || body == null) {
                        Log.e("VentasVM", "Respuesta inválida")
                        error.value = getApplication<Application>().getString(R.string.error_respuesta)
                        return
                    }
                    error.value = null

                    val nuevas = body.ventas
                    Log.d("VentasVM", "Ventas recibidas: " + body.ventas?.size)

                    if (nuevas == null || nuevas.isEmpty()) {
                        ultimaPagina = true
                        return
                    }

                    ventasAcumuladas.addAll(nuevas)
                    ventas.value = ArrayList(ventasAcumuladas)
                    currentPage++
                }

                override fun onFailure(call: Call<VentasPaginadasResponse>, t: Throwable) {
                    if (id != requestId) return
                    cargando = false
                    cargandoLiveData.value = false
                    Log.e("VentasVM", "Error cargando ventas", t)
                    error.value = getApplication<Application>().getString(R.string.error_conexion)
                }
            })
    }
}
