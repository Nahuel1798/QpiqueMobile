package com.example.qpiqueapp.ui.productos

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class CrearProductoViewModel(application: Application) : AndroidViewModel(application) {

    val categorias = MutableLiveData<List<Categorias>>()
    val imagenSeleccionada = MutableLiveData<Uri?>()

    val loading = MutableLiveData(false)
    val mensaje = MutableLiveData<String?>()
    val volverAtras = MutableLiveData<Boolean>()
    val productoCreado = MutableLiveData<Productos?>()

    // Imagen
    fun setImagen(uri: Uri?) {
        imagenSeleccionada.value = uri
    }

    // Categorías
    fun cargarCategorias() {
        ApiClient.getInmoServicio()
            .getCategorias()
            .enqueue(object : Callback<List<Categorias>> {
                override fun onResponse(
                    call: Call<List<Categorias>>,
                    response: Response<List<Categorias>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        categorias.postValue(response.body())
                    } else {
                        mensaje.postValue("Error al cargar categorías")
                    }
                }

                override fun onFailure(call: Call<List<Categorias>>, t: Throwable) {
                    mensaje.postValue("Error de conexión")
                }
            })
    }

    // Guardar
    fun crearProducto(
        nombre: String,
        descripcion: String,
        precioStr: String,
        stockStr: String,
        categoriaId: Int
    ) {
        if (nombre.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
            mensaje.value = "Completa los campos obligatorios"
            return
        }

        val precio: Double
        val stock: Int

        try {
            precio = precioStr.toDouble()
            stock = stockStr.toInt()
        } catch (e: NumberFormatException) {
            mensaje.value = "Precio o stock inválido"
            return
        }

        if (imagenSeleccionada.value == null) {
            mensaje.value = "Selecciona una imagen"
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token == null || token.isEmpty()) {
            mensaje.value = "Sesión expirada"
            volverAtras.value = true
            return
        }

        loading.value = true

        val imagenPart = crearImagenPart(imagenSeleccionada.value, "producto")
        if (imagenPart == null) {
            loading.value = false
            mensaje.value = "Error al procesar la imagen"
            return
        }

        ApiClient.getInmoServicio()
            .crearProducto(
                "Bearer $token",
                texto(nombre),
                texto(descripcion),
                texto(precio.toString()),
                texto(stock.toString()),
                texto(categoriaId.toString()),
                imagenPart
            )
            .enqueue(object : Callback<Productos> {
                override fun onResponse(call: Call<Productos>, response: Response<Productos>) {
                    loading.postValue(false)
                    val producto = response.body()
                    if (response.isSuccessful && producto != null) {
                        mensaje.postValue("Producto creado correctamente")
                        productoCreado.postValue(producto)
                    } else {
                        mensaje.postValue("Error al crear producto")
                    }
                }

                override fun onFailure(call: Call<Productos>, t: Throwable) {
                    loading.postValue(false)
                    mensaje.postValue("Error de conexión")
                }
            })
    }

    // Helpers
    private fun texto(valor: String): RequestBody {
        return RequestBody.create(MediaType.parse("text/plain"), valor)
    }

    private fun crearImagenPart(uri: Uri?, prefijo: String): MultipartBody.Part? {
        if (uri == null) return null

        val input = getApplication<Application>().contentResolver.openInputStream(uri)
            ?: return null

        return try {
            input.use { stream ->
                val file = File(
                    getApplication<Application>().cacheDir,
                    prefijo + "_" + System.currentTimeMillis() + ".jpg"
                )

                FileOutputStream(file).use { os ->
                    val buffer = ByteArray(4096)
                    var read = stream.read(buffer)
                    while (read != -1) {
                        os.write(buffer, 0, read)
                        read = stream.read(buffer)
                    }
                }

                val body = RequestBody.create(MediaType.parse("image/*"), file)
                MultipartBody.Part.createFormData("Imagen", file.name, body)
            }
        } catch (e: Exception) {
            Log.e("IMAGEN_PART", "Error al procesar imagen", e)
            null
        }
    }

    // Eventos
    fun mensajeConsumido() {
        mensaje.value = null
    }

    fun volverConsumido() {
        volverAtras.value = false
    }
}
