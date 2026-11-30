package com.example.qpiqueapp.ui.categoria

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.categoria.Categorias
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

class EditarCategoriaViewModel(application: Application) : AndroidViewModel(application) {

    val categoria = MutableLiveData<Categorias>()
    val imagenSeleccionada = MutableLiveData<Uri?>()
    val loading = MutableLiveData(false)
    val mensaje = MutableLiveData<String?>()
    val volverAtras = MutableLiveData<Boolean>()

    fun inicializar(c: Categorias?) {
        if (c == null) {
            mensaje.value = "Categoría no encontrada"
            volverAtras.value = true
            return
        }
        categoria.value = c
    }

    fun setImagen(uri: Uri?) {
        imagenSeleccionada.value = uri
    }

    fun guardarCambios(context: Context, nombre: String?) {
        if (nombre == null || nombre.trim().isEmpty()) {
            mensaje.value = "Ingrese un nombre"
            return
        }

        val c = categoria.value
        if (c == null) {
            mensaje.value = "Categoría no válida"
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

        val idRB = RequestBody.create(MediaType.parse("text/plain"), c.id.toString())
        val nombreRB = RequestBody.create(MediaType.parse("text/plain"), nombre)

        val imagenPart = crearImagenPart(context)

        ApiClient.getInmoServicio()
            .editarCategoria(
                "Bearer " + token,
                c.id,
                idRB,
                nombreRB,
                imagenPart
            )
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    loading.postValue(false)
                    if (response.isSuccessful) {
                        mensaje.postValue("Categoría actualizada")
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

    private fun crearImagenPart(context: Context): MultipartBody.Part? {
        val uri = imagenSeleccionada.value
        if (uri == null) return null

        try {
            val inputStream = context.contentResolver.openInputStream(uri)!!
            val file = File(context.cacheDir, "categoria_" + System.currentTimeMillis())

            val outputStream = FileOutputStream(file)
            val buffer = ByteArray(4096)
            var read = inputStream.read(buffer)
            while (read != -1) {
                outputStream.write(buffer, 0, read)
                read = inputStream.read(buffer)
            }

            outputStream.close()
            inputStream.close()

            val body = RequestBody.create(
                MediaType.parse(context.contentResolver.getType(uri) ?: "image/*"),
                file
            )

            return MultipartBody.Part.createFormData(
                "imagen",
                file.name,
                body
            )
        } catch (e: Exception) {
            mensaje.postValue("Error al procesar la imagen")
            return null
        }
    }

    fun mensajeConsumido() {
        mensaje.value = null
    }

    fun volverConsumido() {
        volverAtras.value = false
    }
}
