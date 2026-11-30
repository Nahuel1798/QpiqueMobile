package com.example.qpiqueapp.ui.categoria

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EliminarCategoriaViewModel(application: Application) : AndroidViewModel(application) {

    val loading = MutableLiveData(false)
    val eliminado = MutableLiveData(false)
    val mensaje = MutableLiveData<String>()

    fun eliminarCategoria(id: Int) {
        loading.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer " + token

        ApiClient.getInmoServicio()
            .eliminarCategoria(auth, id)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    loading.value = false

                    if (response.isSuccessful) {
                        eliminado.value = true
                        mensaje.value = "Categoria eliminada correctamente"
                        return
                    }

                    eliminado.value = false
                    try {
                        val errorBody = response.errorBody()
                        if (errorBody != null) {
                            mensaje.value = errorBody.string()
                            return
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        if (e.message != null) {
                            mensaje.value = e.message
                        }
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    loading.value = false
                    eliminado.value = false
                    mensaje.value = "Error de conexión con el servidor"
                }
            })
    }
}
