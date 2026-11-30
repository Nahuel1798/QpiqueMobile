package com.example.qpiqueapp.ui.productos

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class EditarProductoViewModel(app: Application) : AndroidViewModel(app) {

    val producto = MutableLiveData<Productos>()
    val categorias = MutableLiveData<List<Categorias>>()
    val imagenSeleccionada = MutableLiveData<Uri?>()

    val loading = MutableLiveData(false)
    val mensaje = MutableLiveData<String?>()
    val volverAtras = MutableLiveData<Boolean>()

    // Init
    fun inicializar(p: Productos?) {
        if (p == null) {
            mensaje.value = "Producto no encontrado"
            volverAtras.value = true
            return
        }
        producto.value = p
    }

    fun setImagen(uri: Uri?) {
        imagenSeleccionada.value = uri
    }

    // Categorias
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
    fun guardarCambios(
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

        val p = producto.value
        if (p == null) {
            mensaje.value = "Producto no disponible"
            volverAtras.value = true
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token == null || token.isEmpty()) {
            mensaje.value = "Sesión no válida"
            volverAtras.value = true
            return
        }

        loading.value = true

        val imagenPart = crearImagenPart()

        ApiClient.getInmoServicio()
            .editarProducto(
                "Bearer $token",
                p.id,
                texto(nombre),
                texto(descripcion),
                texto(precio.toString()),
                texto(stock.toString()),
                texto(categoriaId.toString()),
                // Retrofit admite null en este @Part (como hacía el código Java original)
                MultipartBody.Part::class.java.cast(imagenPart)
            )
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    loading.postValue(false)

                    if (response.isSuccessful) {
                        mensaje.postValue("Producto actualizado")
                        volverAtras.postValue(true)
                    } else {
                        mensaje.postValue("Error al actualizar")
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    loading.postValue(false)
                    mensaje.postValue("Error de conexión")
                }
            })
    }

    private fun texto(valor: String): RequestBody {
        return RequestBody.create(MediaType.parse("text/plain"), valor)
    }

    private fun crearImagenPart(): MultipartBody.Part? {
        val uri = imagenSeleccionada.value ?: return null // solo enviar si hay nueva imagen

        val input = getApplication<Application>().contentResolver.openInputStream(uri)
        if (input == null) {
            mensaje.postValue("Error al procesar la imagen")
            return null
        }

        return try {
            input.use { stream ->
                val file = File(
                    getApplication<Application>().cacheDir,
                    "producto_" + System.currentTimeMillis()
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
                MultipartBody.Part.createFormData("nuevaImagen", file.name, body)
            }
        } catch (e: Exception) {
            mensaje.postValue("Error al procesar la imagen")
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
