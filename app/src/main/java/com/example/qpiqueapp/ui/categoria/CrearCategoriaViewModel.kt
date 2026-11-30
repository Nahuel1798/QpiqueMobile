package com.example.qpiqueapp.ui.categoria

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.request.ApiClient
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class CrearCategoriaViewModel(application: Application) : AndroidViewModel(application) {

    val imagenSeleccionada = MutableLiveData<Uri?>()
    val abrirSelectorImagen = MutableLiveData<Boolean>()
    val creado = MutableLiveData<Boolean>()
    val error = MutableLiveData<String?>()

    fun solicitarSeleccionImagen() {
        abrirSelectorImagen.value = true
    }

    fun onImagenSeleccionada(uri: Uri?) {
        imagenSeleccionada.value = uri
    }

    fun crearCategoria(nombre: String?) {
        if (nombre == null || nombre.trim().isEmpty()) {
            error.value = "Ingrese un nombre"
            return
        }

        val imagenUri = imagenSeleccionada.value
        if (imagenUri == null) {
            error.value = "Seleccione una imagen"
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token == null || token.isEmpty()) {
            error.value = "No hay sesión activa"
            return
        }

        val imagenPart = crearImagenPart(imagenSeleccionada.value, "categoria")
        if (imagenPart == null) {
            error.value = "Error al procesar la imagen"
            return
        }

        val nombreBody = RequestBody.create(MediaType.parse("text/plain"), nombre)

        ApiClient.getInmoServicio()
            .crearCategoria("Bearer " + token, nombreBody, imagenPart)
            .enqueue(object : Callback<Categorias> {
                override fun onResponse(call: Call<Categorias>, response: Response<Categorias>) {
                    if (response.isSuccessful) {
                        creado.value = true
                    } else {
                        error.value = "Error al crear categoría (" + response.code() + ")"
                    }
                }

                override fun onFailure(call: Call<Categorias>, t: Throwable) {
                    error.value = t.message
                }
            })
    }

    private fun crearImagenPart(uri: Uri?, prefijo: String): MultipartBody.Part? {
        if (uri == null) return null

        try {
            getApplication<Application>().contentResolver.openInputStream(uri)!!.use { input ->
                val file = File(
                    getApplication<Application>().cacheDir,
                    prefijo + "_" + System.currentTimeMillis() + ".jpg"
                )

                FileOutputStream(file).use { output ->
                    val buffer = ByteArray(4096)
                    var read = input.read(buffer)
                    while (read != -1) {
                        output.write(buffer, 0, read)
                        read = input.read(buffer)
                    }
                }

                val body = RequestBody.create(MediaType.parse("image/*"), file)

                return MultipartBody.Part.createFormData(
                    "Imagen",
                    file.name,
                    body
                )
            }
        } catch (e: Exception) {
            Log.e("IMAGEN_PART", "Error al procesar imagen", e)
            return null
        }
    }

    fun eventoImagenConsumido() {
        abrirSelectorImagen.value = false
    }

    fun errorMostrado() {
        error.value = null
    }

    fun creadoConsumido() {
        creado.value = false
    }
}
