package com.example.qpiqueapp.ui.usuarios

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.request.ApiClient
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EliminarUsuarioViewModel(application: Application) : AndroidViewModel(application) {

    val loading = MutableLiveData(false)
    val eliminado = MutableLiveData(false)
    val mensaje = MutableLiveData<String>()

    fun eliminarUsuario(id: String?) {
        loading.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        ApiClient.getInmoServicio()
            .eliminarUsuario(auth, id ?: "")
            .enqueue(object : Callback<Void> {

                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    loading.value = false

                    if (response.isSuccessful) {
                        eliminado.value = true
                        mensaje.value = "Usuario eliminado correctamente"
                        return
                    }

                    eliminado.value = false

                    try {
                        response.errorBody()?.let { body ->
                            val obj = JSONObject(body.string())

                            if (obj.has("message")) {
                                mensaje.value = obj.getString("message")
                                return
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    mensaje.value = "No se pudo eliminar el usuario"
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    loading.value = false
                    eliminado.value = false
                    mensaje.value = "Error de conexión con el servidor"
                }
            })
    }
}
