package com.example.qpiqueapp.ui.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BorrarProductoViewModel(app: Application) : AndroidViewModel(app) {

    val loading = MutableLiveData(false)
    val eliminado = MutableLiveData(false)
    val mensaje = MutableLiveData<String?>()

    fun eliminarProducto(id: Int) {
        loading.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        ApiClient.getInmoServicio()
            .eliminarProducto(auth, id)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    loading.value = false

                    if (response.isSuccessful) {
                        eliminado.value = true
                        mensaje.value = "Producto eliminado correctamente"
                        return
                    }

                    if (response.code() == 403) {
                        mensaje.value = "Solo un administrador puede borrar productos"
                    } else if (response.code() == 404) {
                        mensaje.value = "El producto no existe"
                    } else {
                        mensaje.value = "Error al eliminar el producto"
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
