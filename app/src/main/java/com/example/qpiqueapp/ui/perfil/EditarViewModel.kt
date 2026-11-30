package com.example.qpiqueapp.ui.perfil

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.request.ApiClient
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.IOException

class EditarViewModel(application: Application) : AndroidViewModel(application) {

    val perfilLiveData = MutableLiveData<PerfilDto>()
    val loading = MutableLiveData<Boolean>()
    val mensaje = MutableLiveData<String?>()
    val actualizado = MutableLiveData<Boolean>()

    // Cargar perfil desde la API
    fun cargarPerfil() {
        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        ApiClient.getInmoServicio()
            .getProfile(auth)
            .enqueue(object : Callback<PerfilDto> {
                override fun onResponse(call: Call<PerfilDto>, response: Response<PerfilDto>) {
                    if (response.isSuccessful && response.body() != null) {
                        perfilLiveData.value = response.body()
                        println("Perfil cargado: " + response.body()?.nombre)
                        println("Avatar URL: " + response.body()?.avatar)
                    } else {
                        mensaje.value = "Error al cargar el perfil: " + response.code()
                        println("Error al cargar perfil: " + response.code())
                    }
                }

                override fun onFailure(call: Call<PerfilDto>, t: Throwable) {
                    mensaje.value = "Error de conexión: " + t.message
                    t.printStackTrace()
                }
            })
    }

    fun actualizarPerfil(nombre: String, apellido: String, email: String, avatarUri: Uri?) {
        loading.value = true
        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty()) {
            loading.value = false
            mensaje.value = "Todos los campos son obligatorios"
            return
        }

        // Campos de texto
        val nombreBody = RequestBody.create(MediaType.parse("text/plain"), nombre)
        val apellidoBody = RequestBody.create(MediaType.parse("text/plain"), apellido)
        val emailBody = RequestBody.create(MediaType.parse("text/plain"), email)

        var avatarPart: MultipartBody.Part? = null

        if (avatarUri != null) {
            try {
                val inputStream = getApplication<Application>().contentResolver.openInputStream(avatarUri)
                    ?: throw IOException("No se pudo abrir la imagen")

                val buffer = ByteArrayOutputStream()
                val data = ByteArray(4096)
                var nRead: Int

                while (inputStream.read(data, 0, data.size).also { nRead = it } != -1) {
                    buffer.write(data, 0, nRead)
                }

                buffer.flush()
                val bytes = buffer.toByteArray()
                inputStream.close()

                val fileBody = RequestBody.create(MediaType.parse("image/*"), bytes)

                avatarPart = MultipartBody.Part.createFormData(
                    "AvatarFile",
                    "avatar.jpg",
                    fileBody
                )
            } catch (e: Exception) {
                e.printStackTrace()
                loading.value = false
                mensaje.value = "Error al leer la imagen"
                return
            }
        }

        // Llamada a la API
        ApiClient.getInmoServicio()
            // Retrofit admite null en este @Part (como hacía el código Java original)
            .updateMyProfile(
                auth,
                nombreBody,
                apellidoBody,
                emailBody,
                MultipartBody.Part::class.java.cast(avatarPart)
            )
            .enqueue(object : Callback<PerfilDto> {
                override fun onResponse(call: Call<PerfilDto>, response: Response<PerfilDto>) {
                    loading.value = false
                    if (response.isSuccessful && response.body() != null) {
                        perfilLiveData.value = response.body()
                        mensaje.value = "Perfil actualizado correctamente"
                        actualizado.value = true
                    } else {
                        try {
                            val error = response.errorBody()?.string() ?: "Error desconocido"
                            mensaje.value = "Error al actualizar perfil: $error"
                        } catch (e: Exception) {
                            mensaje.value = "Error al actualizar perfil"
                        }
                    }
                }

                override fun onFailure(call: Call<PerfilDto>, t: Throwable) {
                    loading.value = false
                    mensaje.value = "Error de conexión: " + t.message
                }
            })
    }
}
