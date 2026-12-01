package com.example.qpiqueapp.ui.inventario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.productos.ProductosResponse
import com.example.qpiqueapp.request.ApiClient
import okhttp3.MediaType
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReponerInventarioViewModel(application: Application) : AndroidViewModel(application) {

    enum class FiltroStock { TODOS, SIN_STOCK, STOCK_BAJO }

    companion object {
        /** Mismo umbral que usa el resumen del inicio. */
        const val UMBRAL_STOCK = 5
        private const val PAGE_SIZE = 100
        private const val MAX_PAGINAS = 50
    }

    val productos = MutableLiveData<List<Productos>>(emptyList())
    val cargando = MutableLiveData(false)
    val error = MutableLiveData<String?>(null)
    val filtro = MutableLiveData(FiltroStock.TODOS)
    val totalReponer = MutableLiveData(0)
    val totalSinStock = MutableLiveData(0)
    val mensaje = MutableLiveData<String?>(null)
    val reponiendoId = MutableLiveData<Int?>(null)

    private val todos = mutableListOf<Productos>()
    private var textoBusqueda: String? = null
    private var generacion = 0

    fun cargar(forzar: Boolean = false) {
        if (!forzar && todos.isNotEmpty()) return

        generacion++
        val actual = generacion
        todos.clear()
        error.value = null
        cargando.value = true
        cargarPagina(1, actual)
    }

    fun buscar(texto: String?) {
        val nuevo = texto?.trim()?.takeIf { it.isNotEmpty() }
        if (nuevo == textoBusqueda && todos.isNotEmpty()) return
        textoBusqueda = nuevo
        cargar(forzar = true)
    }

    fun seleccionarFiltro(nuevo: FiltroStock) {
        if (filtro.value == nuevo) return
        filtro.value = nuevo
        aplicarFiltro()
    }

    /**
     * Suma unidades al stock del producto reutilizando el endpoint de edición.
     * El backend recibe el producto completo con el nuevo stock y sin imagen nueva.
     */
    fun reponerStock(producto: Productos, cantidad: Int) {
        if (cantidad <= 0) {
            mensaje.value = getApplication<Application>().getString(R.string.reponer_error_cantidad)
            return
        }
        if (reponiendoId.value != null) {
            mensaje.value = getApplication<Application>().getString(R.string.reponer_espera)
            return
        }

        val token = ApiClient.leerToken(getApplication())
        if (token.isNullOrEmpty()) {
            mensaje.value = getApplication<Application>().getString(R.string.error_autenticacion)
            return
        }

        reponiendoId.value = producto.id
        val nuevoStock = producto.stock + cantidad

        ApiClient.getInmoServicio()
            .editarProducto(
                "Bearer $token",
                producto.id,
                texto(producto.nombre.orEmpty()),
                texto(producto.descripcion.orEmpty()),
                texto(producto.precio.toString()),
                texto(nuevoStock.toString()),
                texto(producto.CategoriaId.toString()),
                null
            )
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    reponiendoId.value = null

                    if (!response.isSuccessful) {
                        mensaje.value = getApplication<Application>()
                            .getString(R.string.reponer_error_actualizar)
                        return
                    }

                    val indice = todos.indexOfFirst { it.id == producto.id }
                    if (indice >= 0) {
                        todos[indice] = producto.copy(stock = nuevoStock)
                    }
                    aplicarFiltro()
                    mensaje.value = getApplication<Application>()
                        .getString(R.string.reponer_exito, nuevoStock)
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    reponiendoId.value = null
                    mensaje.value = getApplication<Application>()
                        .getString(R.string.error_conexion)
                }
            })
    }

    fun mensajeConsumido() {
        mensaje.value = null
    }

    private fun cargarPagina(page: Int, actual: Int) {
        ApiClient.getInmoServicio()
            .getProductos(null, textoBusqueda, page, PAGE_SIZE)
            .enqueue(object : Callback<ProductosResponse> {
                override fun onResponse(
                    call: Call<ProductosResponse>,
                    response: Response<ProductosResponse>
                ) {
                    if (actual != generacion) return

                    val body = response.body()
                    if (!response.isSuccessful || body == null) {
                        finalizarConError(R.string.error_respuesta)
                        return
                    }

                    todos.addAll(body.productos)

                    val quedanPaginas = if (body.total > 0) {
                        todos.size < body.total
                    } else {
                        body.productos.size >= PAGE_SIZE
                    }
                    val hayMas = body.productos.isNotEmpty() &&
                        quedanPaginas &&
                        page < MAX_PAGINAS

                    if (hayMas) {
                        cargarPagina(page + 1, actual)
                    } else {
                        finalizar()
                    }
                }

                override fun onFailure(call: Call<ProductosResponse>, t: Throwable) {
                    if (actual != generacion) return
                    finalizarConError(R.string.error_conexion)
                }
            })
    }

    private fun finalizar() {
        cargando.value = false
        aplicarFiltro()
    }

    private fun finalizarConError(mensaje: Int) {
        cargando.value = false
        error.value = getApplication<Application>().getString(mensaje)
        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        val bajos = todos
            .filter { it.stock <= UMBRAL_STOCK }
            .sortedWith(compareBy<Productos>({ it.stock }, { it.nombre.orEmpty().lowercase() }))

        totalReponer.value = bajos.size
        totalSinStock.value = bajos.count { it.stock <= 0 }

        productos.value = when (filtro.value ?: FiltroStock.TODOS) {
            FiltroStock.TODOS -> bajos
            FiltroStock.SIN_STOCK -> bajos.filter { it.stock <= 0 }
            FiltroStock.STOCK_BAJO -> bajos.filter { it.stock in 1..UMBRAL_STOCK }
        }
    }

    private fun texto(valor: String): RequestBody {
        return RequestBody.create(MediaType.parse("text/plain"), valor)
    }
}
