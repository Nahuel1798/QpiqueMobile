package com.example.qpiqueapp.ui.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BorrarVentasViewModel(app: Application) : AndroidViewModel(app) {

    val loading = MutableLiveData(false)
    val eliminado = MutableLiveData(false)
    val mensaje = MutableLiveData<String>()

    fun eliminarVenta(id: Int) {
        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        ApiClient.getInmoServicio()
            .eliminarVenta(auth, id)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    loading.value = false
                    if (response.isSuccessful) {
                        eliminado.value = true
                        mensaje.value = "Venta eliminada correctamente"
                        return
                    }
                    eliminado.value = false
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    loading.value = false
                    eliminado.value = false
                    mensaje.value = "Error de conexión con el servidor"
                }
            })
    }
}
